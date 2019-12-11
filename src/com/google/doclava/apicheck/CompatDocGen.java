/*
 * Copyright (C) 2019 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.google.doclava.apicheck;

import com.google.clearsilver.jsilver.data.Data;
import com.google.clearsilver.jsilver.data.DefaultData;
import com.google.doclava.ClassInfo;
import com.google.doclava.Comment;
import com.google.doclava.LinkReference;
import com.google.doclava.SeeTagInfo;
import com.google.doclava.SourcePositionInfo;
import com.google.doclava.TagInfo;
import com.google.doclava.apicheck.XmlApiFile;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.InputStream;
import java.util.Map;

public class CompatDocGen {

    public static void main(String[] args) throws FileNotFoundException, ApiParseException {
        String apiXml = args[0];
        InputStream in = new FileInputStream(new File(apiXml));
        ApiInfo apiInfo = XmlApiFile.parseApi(in);
        ClassInfo definedIn = apiInfo.findClass("java.net.NetworkInterface");
        Comment c = new Comment("Something about {@link android.app.Activity#onResume()} yeah", definedIn, new SourcePositionInfo("dummy.java", 1, 1));
        TagInfo[] tags = c.tags();
        System.out.println("Tags: " + tags.length);
        for (TagInfo tag : tags) {
            Data data = new DefaultData();
            tag.makeHDF(data, "");
            printHdf(data, "");
            if (tag instanceof SeeTagInfo) {
                System.out.println("See label: " + ((SeeTagInfo) tag).label());
            }
        }
    }

    private static void printHdf(Data data, String indent) {
        System.out.println(indent + "path: " + data.getFullPath());
        System.out.println(indent + "value: " + data.getValue());
        for (Map.Entry<String, String> e : data.getAttributes()) {
            System.out.println(indent + "  " + e.getKey() + ": " + e.getValue());
        }
        for (Data child : data.getChildren()) {
            printHdf(child, indent + "  ");
        }
    }
}
