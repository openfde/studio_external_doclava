/*
 * Copyright (C) 2022 Google Inc.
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

package com.google.stubdoclet;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import javax.tools.DocumentationTool;
import javax.tools.StandardJavaFileManager;
import jdk.javadoc.doclet.DocletEnvironment;
import jdk.javadoc.doclet.Reporter;

class FileManager {

  final DocletEnvironment docEnv;
  final StandardJavaFileManager fileManager;
  private String destDirName;
  private Path destDir;

  public FileManager(DocletEnvironment docEnv) {
    this.docEnv = docEnv;
    this.fileManager = (StandardJavaFileManager) docEnv.getJavaFileManager();
  }

  public void setDestPath(String destDirName) {
    if (!destDirName.isEmpty()
        || !fileManager.hasLocation(DocumentationTool.Location.DOCUMENTATION_OUTPUT)) {
      try {
        String dirName = destDirName.isEmpty() ? "." : destDirName;
        Path dir = Paths.get(dirName);
        fileManager.setLocationFromPaths(DocumentationTool.Location.DOCUMENTATION_OUTPUT, Arrays.asList(dir));
      } catch (IOException e) {
        // generic IOException from file manager, setting location, e.g. file not a directory
        // TODO: report error
      }
      // destDir = fileManager.getLocationAsPaths(DocumentationTool.Location.DOCUMENTATION_OUTPUT).iterator().next();
    }

    this.destDirName = destDirName;
  }

  public OutpuFile createFileForDirectory(String file) {
    return new OutpuFile(Paths.get(file));
  }

  public OutpuFile createFileForInput(Path file) {
      return new OutpuFile(file);
  }

  public void initDestDirectory() /*throws DocletException*/ {
    if (!destDirName.isEmpty()) {
      OutpuFile dir = createFileForDirectory(destDirName);
      if (!dir.exists()) {
        //Create the output directory (in case it doesn't exist yet)
        // TODO: report error
        dir.mkdirs();
      } else if (!dir.isDirectory()) {
        // TODO: report error
        // throw new SimpleDocletException(messages.getResources().getText(
        //     "doclet.destination_directory_not_directory_0",
        //     dir.getPath()));
      } else if (!dir.canWrite()) {
        // TODO: report error
        // throw new SimpleDocletException(messages.getResources().getText(
        //     "doclet.destination_directory_not_writable_0",
        //     dir.getPath()));
      }
    }
  }
}
