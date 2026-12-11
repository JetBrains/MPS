/*
 * Copyright 2026 JetBrains s.r.o.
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
package jetbrains.mps.ant;

import org.junit.Test;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.Deque;

import static org.junit.Assert.assertEquals;
import static org.junit.Assume.assumeNotNull;

public class ParallelLayoutAntTest {
  private static final int MAX_OUTPUT_LINES = 30;

  @Test
  public void checksGeneratedLayoutAndArtifacts() throws IOException, InterruptedException {
    String antHomeProperty = System.getProperty("ant.home");
    String mpsHome = System.getProperty("mps_home");
    String script = System.getProperty("parallel.layout.test.script");
    assumeNotNull(antHomeProperty, mpsHome, script);

    Path java = Path.of(System.getProperty("java.home"), "bin", "java");
    Path antHome = Path.of(antHomeProperty);
    Process ant = new ProcessBuilder(java.toString(),
                                     "-Dant.home=" + antHome,
                                     "-jar", antHome.resolve("lib/ant-launcher.jar").toString(),
                                     "-Dmps_home=" + mpsHome,
                                     "-f", script)
        .redirectErrorStream(true)
        .start();
    Deque<String> outputTail = new ArrayDeque<>(MAX_OUTPUT_LINES);
    try (BufferedReader output = ant.inputReader()) {
      String line;
      while ((line = output.readLine()) != null) {
        System.out.println(line);
        if (outputTail.size() == MAX_OUTPUT_LINES) {
          outputTail.removeFirst();
        }
        outputTail.addLast(line);
      }
      assertEquals("parallelLayoutTest.xml failed. Last Ant output lines:\n" + String.join("\n", outputTail), 0, ant.waitFor());
    } finally {
      ant.destroy();
    }
  }
}
