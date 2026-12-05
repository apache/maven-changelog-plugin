---
title: Controlling SCM Access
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


# Controlling SCM Access

## One SCM query for all reports

The first report that runs writes the change sets to `target/changelog.xml`. The other reports, and
later builds, read that file instead of querying the SCM again, as long as it is younger than
`outputXMLExpiration` minutes (default 60). Set `outputXMLExpiration` to `0` to query the SCM on every
build, for example while you try out a configuration.

In offline mode (`mvn -o`) the plugin needs a cached `target/changelog.xml`, and fails with
"This report requires online mode" without one.

## Choosing the connection

The plugin reads the SCM location from `<project><scm><connection>`. To use
`<developerConnection>` instead, for example because only that one carries credentials:

```xml
<project>
  ...
  <reporting>
    <plugins>
      <plugin>
        <groupId>org.apache.maven.plugins</groupId>
        <artifactId>maven-changelog-plugin</artifactId>
        <configuration>
          <connectionType>developerConnection</connectionType>
        </configuration>
      </plugin>
    </plugins>
  </reporting>
  ...
</project>
```

For providers that take credentials, such as Subversion, the plugin reads them from the `<server>` in
your `settings.xml` whose `id` is the host name of the repository, followed by `:port` when the
connection URL has a port. The `username`, `password`, `privateKey` and `passphrase` parameters
override the server entry; keep them out of the POM.

## Skipping the reports

Set `changelog.skip` to `true`, for example `mvn site -Dchangelog.skip=true`, to skip all three
reports in a build.
