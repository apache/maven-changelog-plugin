---
title: Modifying SCM Links
author: 
  - Dennis Lundberg
date: November 2006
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


# Modifying SCM Links

The reports link each file and revision to a web view of your repository. By default the links start
from `<project><scm><url>`, and the revision links use the query format of ViewVC
(`?rev=...&content-type=text/vnd.viewcvs-markup`). For any other web frontend, such as GitHub,
GitLab or Gitea, set the link templates yourself.

Three parameters control the links:

| Parameter | Used for | Tokens |
|---|---|---|
| `displayFileDetailUrl` | a file | `%FILE%` |
| `displayFileRevDetailUrl` | a file at a given revision; defaults to `displayFileDetailUrl` | `%FILE%`, `%REV%` |
| `displayChangeSetDetailUrl` | a change set (a commit) | `%REV%` |

`%FILE%` is the path of the file as your SCM reports it. For Git that is the path from the root of the
repository, such as `src/main/java/Foo.java`. A template without `%FILE%` gets the path appended at
the end.

## GitHub

The following configuration links files to the default branch, revisions of a file to that commit,
and change sets to the commit page:

```xml
<project>
  ...
  <reporting>
    <plugins>
      <plugin>
        <groupId>org.apache.maven.plugins</groupId>
        <artifactId>maven-changelog-plugin</artifactId>
        <configuration>
          <displayFileDetailUrl>https://github.com/your-org/your-project/blob/main/%FILE%</displayFileDetailUrl>
          <displayFileRevDetailUrl>https://github.com/your-org/your-project/blob/%REV%/%FILE%</displayFileRevDetailUrl>
          <displayChangeSetDetailUrl>https://github.com/your-org/your-project/commit/%REV%</displayChangeSetDetailUrl>
        </configuration>
      </plugin>
    </plugins>
  </reporting>
  ...
</project>
```

## Repository browsers that need encoded paths

Some repository browsers, such as Gitblit, expect the slashes in a file path to be URL-encoded. Set
`encodeFileUri` to `true` to encode `%FILE%`.

## Leaving out files and revisions

To list only the date, author and message of each change, set `omitFileAndRevision` to `true`.
