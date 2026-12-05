---
title: Linking Issue IDs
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


# Linking Issue IDs

The changelog report turns issue IDs in commit messages into links. Two parameters control this:

- `issueIDRegexPattern`, a Java regular expression that finds the IDs. The default,
  `[a-zA-Z]{2,}-\d+`, matches JIRA-style keys such as `MCHANGELOG-79`.
- `issueLinkUrl`, the link target. `%ISSUE%` is replaced with the matched text; without the token,
  the matched text is appended to the URL. The default points to the ASF JIRA.

The link takes the whole match of the pattern, so the pattern must match only the ID.

## JIRA

```xml
<project>
  ...
  <reporting>
    <plugins>
      <plugin>
        <groupId>org.apache.maven.plugins</groupId>
        <artifactId>maven-changelog-plugin</artifactId>
        <configuration>
          <issueLinkUrl>https://jira.example.com/browse/%ISSUE%</issueLinkUrl>
        </configuration>
      </plugin>
    </plugins>
  </reporting>
  ...
</project>
```

## GitHub pull requests

A pull request merged with "Squash and merge" ends its commit subject with the number, such as
`Fix the date format (#123)`. Lookarounds keep the `#` and the parentheses out of the match, so only
the number becomes the link:

```xml
<project>
  ...
  <reporting>
    <plugins>
      <plugin>
        <groupId>org.apache.maven.plugins</groupId>
        <artifactId>maven-changelog-plugin</artifactId>
        <configuration>
          <issueIDRegexPattern>(?<=\(#)\d+(?=\))</issueIDRegexPattern>
          <issueLinkUrl>https://github.com/your-org/your-project/pull/%ISSUE%</issueLinkUrl>
        </configuration>
      </plugin>
    </plugins>
  </reporting>
  ...
</project>
```

GitHub redirects a pull request URL to the issue of the same number, so `/pull/` also works for
issue references. A plain `#\d+` pattern would also match references to other repositories, such
as `other-org/other-repo#45`, and link them to your own.
