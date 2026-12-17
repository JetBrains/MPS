/*
 * Copyright 2003-2026 JetBrains s.r.o.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package jetbrains.mps.nodefs;

import jetbrains.mps.smodel.SNodePointer;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.mps.openapi.model.SModelReference;
import org.jetbrains.mps.openapi.model.SNodeId;
import org.jetbrains.mps.openapi.model.SNodeReference;
import org.jetbrains.mps.openapi.module.SModuleReference;
import org.jetbrains.mps.openapi.persistence.PersistenceFacade;

import java.io.ByteArrayOutputStream;
import java.net.URI;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;

/**
 * Paths of node and model files, made of persistent references, so that the platform gets the file for a path it has saved (restored editors,
 * editor history) right away, without a repository, and the same file for the same node no matter how the file has been obtained.
 * <p>
 * The full URL of a file is a URI: {@code mps://node-ptr/<node reference>?project=<key>#<name>}, or {@code mps://model-ptr/<model reference>?project=<key>#<name>}.
 * Path of a file is what follows {@code mps://}.
 * <ul>
 *   <li>{@code project} is the key of the repository the file comes from: {@code Project.getLocationHash()} for a project repository, an
 *   {@linkplain #isIsolatedKey(String) isolated} key for a repository with own nodes (e.g. VCS diff), none for the global repository.</li>
 *   <li>Identity of a file is the key together with the reference. The name in the fragment is there solely to present a file which node is not known yet,
 *   it changes when the node is renamed. Never compare URLs of node files as strings, compare files.</li>
 *   <li>Reference, key and name are percent-encoded in a canonical way (UTF-8, uppercase hex), see {@link #encode(String)}.</li>
 *   <li>Parse paths with {@link #parse(String)} only. It prepends {@code mps://}, without it the string is not a URI.</li>
 * </ul>
 * Prior to 2026.3, paths were name-based, {@code node://<module>/<model>/<root>} and {@code model://<module>/<model>}, see {@link #isLegacy(String)}.
 *
 * @since 2026.3
 */
/*package*/ final class NodeFilePaths {
  /*package*/ static final String NODE_KIND = "node-ptr";
  /*package*/ static final String MODEL_KIND = "model-ptr";
  private static final String URL_PREFIX = "mps://";
  private static final String PROJECT_PARAM = "project=";
  private static final String ISOLATED_KEY_PREFIX = "isolated:";
  // RFC 3986 unreserved, plus sub-delims and ':', '@', '/' that are safe in any component. Not '&', '=', '+' (query), never '?', '#', '%'.
  private static final String UNENCODED = "-._~():/@!$'*,;";

  private NodeFilePaths() {
  }

  /**
   * Parsed path of a node or model file, exactly one of {@code node} and {@code model} is not null.
   *
   * @param key  repository key, {@code null} for the global repository
   * @param name name to present the file with until its node/model is known, {@code null} if none
   */
  /*package*/ record Parsed(@Nullable SNodeReference node, @Nullable SModelReference model, @Nullable String key, @Nullable String name) {
  }

  @NotNull
  /*package*/ static SNodeReference normalize(@NotNull SNodeReference ref) {
    // PersistenceFacade serializes SNodePointer only
    return ref instanceof SNodePointer ? ref : new SNodePointer(ref.getModelReference(), ref.getNodeId());
  }

  @NotNull
  /*package*/ static String nodePath(@NotNull SNodeReference ref, @Nullable String key, @Nullable String name) {
    return path(NODE_KIND, PersistenceFacade.getInstance().asString(normalize(ref)), key, name);
  }

  @NotNull
  /*package*/ static String modelPath(@NotNull SModelReference ref, @Nullable String key, @Nullable String name) {
    return path(MODEL_KIND, PersistenceFacade.getInstance().asString(ref), key, name);
  }

  @NotNull
  private static String path(@NotNull String kind, @NotNull String ref, @Nullable String key, @Nullable String name) {
    StringBuilder sb = new StringBuilder(kind).append('/').append(encode(ref));
    if (key != null) {
      sb.append('?').append(PROJECT_PARAM).append(encode(key));
    }
    if (name != null && !name.isEmpty()) {
      sb.append('#').append(encode(name));
    }
    return sb.toString();
  }

  /**
   * @return parsed path, or {@code null} if the path is not a (well-formed) path of a node or model file, e.g. a legacy one
   */
  @Nullable
  /*package*/ static Parsed parse(@NotNull String path) {
    if (!path.startsWith(NODE_KIND + '/') && !path.startsWith(MODEL_KIND + '/')) {
      return null;
    }
    try {
      final URI uri = new URI(URL_PREFIX + path);
      final String kind = uri.getRawAuthority();
      final String rawPath = uri.getRawPath();
      if (rawPath == null || rawPath.length() < 2) {
        return null;
      }
      final String ref = decode(rawPath.substring(1));
      final String key = projectKey(uri.getRawQuery());
      final String rawFragment = uri.getRawFragment();
      final String name = rawFragment == null || rawFragment.isEmpty() ? null : decode(rawFragment);
      if (NODE_KIND.equals(kind)) {
        SNodeReference nodeRef = PersistenceFacade.getInstance().createNodeReference(ref);
        if (nodeRef.getModelReference() == null || nodeRef.getNodeId() == null) {
          return null;
        }
        return new Parsed(normalize(nodeRef), null, key, name);
      }
      if (MODEL_KIND.equals(kind)) {
        return new Parsed(null, PersistenceFacade.getInstance().createModelReference(ref), key, name);
      }
      return null;
    } catch (URISyntaxException | RuntimeException ex) {
      // malformed path or reference, e.g. unknown model id kind
      return null;
    }
  }

  @Nullable
  private static String projectKey(@Nullable String rawQuery) {
    if (rawQuery == null) {
      return null;
    }
    for (String param : rawQuery.split("&")) {
      if (param.startsWith(PROJECT_PARAM)) {
        return decode(param.substring(PROJECT_PARAM.length()));
      }
    }
    return null;
  }

  /**
   * @return {@code true} for a path persisted by MPS prior to 2026.3. Shall cease to exist in a release or two.
   */
  /*package*/ static boolean isLegacy(@NotNull String path) {
    return path.startsWith(MPSNodeVirtualFile.LEGACY_NODE_PREFIX) || path.startsWith(MPSModelVirtualFile.LEGACY_MODEL_PREFIX);
  }

  /**
   * Keys of repositories with own nodes are never persisted, and never denote a project ({@code Project.getLocationHash()} doesn't use {@code ':'}).
   */
  @NotNull
  /*package*/ static String isolatedKey(int index) {
    return ISOLATED_KEY_PREFIX + index;
  }

  /*package*/ static boolean isIsolatedKey(@NotNull String key) {
    return key.startsWith(ISOLATED_KEY_PREFIX);
  }

  /**
   * Human-readable {@code module/model/node} path composed solely from the reference, for a node we can't resolve (yet).
   *
   * @param name name of the node if known, its id otherwise
   */
  @NotNull
  /*package*/ static String readablePath(@NotNull SNodeReference ref, @Nullable String name) {
    StringBuilder sb = new StringBuilder();
    SModelReference modelRef = ref.getModelReference();
    if (modelRef != null) {
      sb.append(readablePath(modelRef)).append('/');
    }
    SNodeId nodeId = ref.getNodeId();
    if (name != null && !name.isEmpty()) {
      sb.append(name);
    } else if (nodeId != null) {
      sb.append(nodeId);
    }
    return sb.toString();
  }

  @NotNull
  /*package*/ static String readablePath(@NotNull SModelReference modelRef) {
    SModuleReference moduleRef = modelRef.getModuleReference();
    String modelName = modelRef.getName().getValue();
    return moduleRef == null ? modelName : moduleRef.getModuleName() + '/' + modelName;
  }

  /**
   * Canonical percent-encoding: UTF-8 bytes of anything but {@link #UNENCODED} characters, uppercase hex.
   */
  @NotNull
  /*package*/ static String encode(@NotNull String s) {
    StringBuilder sb = null;
    for (int i = 0; i < s.length(); i++) {
      char c = s.charAt(i);
      if (isUnencoded(c)) {
        if (sb != null) {
          sb.append(c);
        }
        continue;
      }
      if (sb == null) {
        sb = new StringBuilder(s.length() + 16).append(s, 0, i);
      }
      int end = Character.isHighSurrogate(c) && i + 1 < s.length() ? i + 2 : i + 1;
      for (byte b : s.substring(i, end).getBytes(StandardCharsets.UTF_8)) {
        sb.append('%').append(Character.toUpperCase(Character.forDigit((b >> 4) & 0xF, 16))).append(Character.toUpperCase(Character.forDigit(b & 0xF, 16)));
      }
      i = end - 1;
    }
    return sb == null ? s : sb.toString();
  }

  private static boolean isUnencoded(char c) {
    return (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z') || (c >= '0' && c <= '9') || UNENCODED.indexOf(c) >= 0;
  }

  /**
   * @throws IllegalArgumentException if the string is not properly encoded
   */
  @NotNull
  /*package*/ static String decode(@NotNull String s) {
    if (s.indexOf('%') < 0) {
      return s;
    }
    ByteArrayOutputStream bytes = new ByteArrayOutputStream(s.length());
    for (int i = 0; i < s.length(); i++) {
      char c = s.charAt(i);
      if (c == '%') {
        if (i + 2 >= s.length()) {
          throw new IllegalArgumentException("Incomplete escape sequence in " + s);
        }
        int hi = Character.digit(s.charAt(i + 1), 16);
        int lo = Character.digit(s.charAt(i + 2), 16);
        if (hi < 0 || lo < 0) {
          throw new IllegalArgumentException("Malformed escape sequence in " + s);
        }
        bytes.write((hi << 4) | lo);
        i += 2;
      } else {
        byte[] b = String.valueOf(c).getBytes(StandardCharsets.UTF_8);
        bytes.write(b, 0, b.length);
      }
    }
    return bytes.toString(StandardCharsets.UTF_8);
  }
}
