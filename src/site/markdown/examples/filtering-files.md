---
title: Filtering Files
---

<!--
Licensed to the Apache Software Foundation (ASF) under one
or more contributor license agreements.  See the NOTICE file
distributed with this work for additional information
regarding copyright ownership.  The ASF licenses this file
to you under the Apache License, Version 2.0 (the
"License"); you may not use this file except in compliance
with the License.  You may obtain a copy of the License at

http://www.apache.org/licenses/LICENSE-2.0

Unless required by applicable law or agreed to in writing,
software distributed under the License is distributed on an
"AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY
KIND, either express or implied.  See the License for the
specific language governing permissions and limitations
under the License.
-->

# Filtering Files

Use `includes` and `excludes` to limit the reports to some of the files in your repository. A change
set whose files are all filtered out disappears from the reports.

The patterns match the whole path of a file as your SCM reports it; for Git, the path from the root of
the repository. `*` matches any characters except `/`, and `**` matches any characters including `/`.
A file is kept when it matches at least one include, or when there are no includes, and matches no
exclude.

The following configuration reports only the main sources, and leaves out generated parsers:

```xml
<project>
  ...
  <reporting>
    <plugins>
      <plugin>
        <groupId>org.apache.maven.plugins</groupId>
        <artifactId>maven-changelog-plugin</artifactId>
        <configuration>
          <includes>
            <include>src/main/**</include>
          </includes>
          <excludes>
            <exclude>**/*Parser.java</exclude>
          </excludes>
        </configuration>
      </plugin>
    </plugins>
  </reporting>
  ...
</project>
```

The plugin filters the change sets before it caches them in `target/changelog.xml`. After you change
the filters, delete that file or set `outputXMLExpiration` to `0`; see
[Controlling SCM Access](./controlling-scm-access.html).
