/*
 * Copyright 2003-2022 JetBrains s.r.o.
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
package jetbrains.mps.errors.messageTargets;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.mps.annotations.Immutable;
import org.jetbrains.mps.openapi.language.SAbstractLink;

/**
 * Cyril.Konopko, 18.02.2010
 */
@Immutable
public final class ReferenceMessageTarget implements MessageTarget {
  private final SAbstractLink myRole;

  // despite the 'reference' in the name, class serves both aggregations and associations
  public ReferenceMessageTarget(@NotNull SAbstractLink role) {
    myRole = role;
  }

  @Override
  public MessageTargetEnum getTarget() {
    return MessageTargetEnum.REFERENCE;
  }

  @Override
  public String getRole() {
    return myRole.getName();
  }

  @Override
  public boolean sameAs(MessageTarget errorTarget) {
    return errorTarget instanceof ReferenceMessageTarget
      && ((ReferenceMessageTarget) errorTarget).myRole.equals(myRole);
  }

  @Override
  public int sameAsHashCode() {
    return myRole.hashCode();
  }
}
