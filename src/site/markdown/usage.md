---
title: Usage
author: 
  - 31 July 2006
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


# Usage

The reports may use either `range`, `date`, or `tag` as the type for generating the reports. Only one type can be set. The change sets can be configured by setting the correct parameter for the chosen type. If `type` "date" is chosen, then the parameter `dates` should contain the start and stop dates for the date range. Similar configurations should be made for the "range" and "tag" types.

To generate the changelog reports, just add the following in your project's `pom.xml`:

```xml
<project>
  ...
  <reporting>
    <plugins>
      <plugin>
        <groupId>org.apache.maven.plugins</groupId>
        <artifactId>maven-changelog-plugin</artifactId>
      </plugin>
    </plugins>
  </reporting>
  ...
</project>
```

Aside from the required plugin configuration parameters needed to generate the reports, all reports will refer to the `scm` elements inside the project descriptor for details regarding the connection to the project's SCM. Here is an example of the scm element inside the `pom.xml`:

```
<project>
  ...
  <scm>
    <connection>scm:git:https://github.com/your-org/your-project.git</connection>
    <developerConnection>scm:git:git@github.com:your-org/your-project.git</developerConnection>
    <url>https://github.com/your-org/your-project/tree/main</url>
  </scm>
  ...
</project>
```

Please refer to the Maven project descriptor for the description of the `scm` elements. It can be found [here](https://maven.apache.org/ref/current/maven-model/maven.html#class_scm).

When you execute `mvn site`, you will see that the `changelog`, `dev-activity` and `file-activity` reports are included in the generated site.

Each report can also run on its own, for example `mvn changelog:changelog`; it then writes its page to
`target/reports`. The [examples](./index.html#Examples) show how to link files, commits and issue IDs to
your web frontend.

## Troubleshooting

### The changelog report is empty

The reports are built from `target/changelog.xml`. Check that file first: if it is empty, the plugin got
no change sets from your SCM.

- Run `mvn -X changelog:changelog` and look for the `Executing:` line: run that SCM command yourself
  to see what it returns.
- Run `mvn scm:changelog` from the [Maven SCM Plugin](https://maven.apache.org/scm/maven-scm-plugin/changelog-mojo.html):
  if it fails too, the `<scm>` element of your POM is wrong.
- Delete `target/changelog.xml` after a configuration change; the plugin reuses it for
  `outputXMLExpiration` minutes. See [Controlling SCM Access](./examples/controlling-scm-access.html).

### The dates look wrong

`dateFormat` tells the SCM provider how to read the dates in the SCM output; it does not format the
report, and a wrong value garbles the dates. The `dates` of the `date` type always use `yyyy-MM-dd`.
To change the dates in the report headings, use `headingDateFormat`; see
[Changing the Heading Date Format](./examples/changing-heading-date-format.html).

### Developer names are not linked to the team page

The reports link an author to the [team page](./team.html) when the author, as the SCM reports it,
matches the `id` or `name` of a `<developer>` in your POM. Other authors are listed without a link.

### The modules of a multi-module project have the wrong SCM URL

A module that defines no `<scm>` inherits its parent's, with the module's `artifactId` appended. Run
`mvn help:effective-pom` in the module to see the URL the plugin uses, and set `<scm>` in the module if
it differs from the repository layout.

Sample Changelog report
-----------------------

![Sample Changelog Report](images/sample-changelog-report.PNG)

*Sample Changelog Report*

For a live report [look here](./changelog.html).

Sample Developer Activity report
--------------------------------

![Sample Developer Activity Report](images/sample-dev-activity-report.PNG)

*Sample Developer Activity Report*

For a live report [look here](./dev-activity.html).

Sample File Activity report
---------------------------

![Sample File Activity Report](images/sample-file-activity-report.PNG)

*Sample File Activity Report*

For a live report [look here](./file-activity.html).
