<!---
 Licensed to the Apache Software Foundation (ASF) under one or more
 contributor license agreements.  See the NOTICE file distributed with
 this work for additional information regarding copyright ownership.
 The ASF licenses this file to You under the Apache License, Version 2.0
 (the "License"); you may not use this file except in compliance with
 the License.  You may obtain a copy of the License at

      http://www.apache.org/licenses/LICENSE-2.0

 Unless required by applicable law or agreed to in writing, software
 distributed under the License is distributed on an "AS IS" BASIS,
 WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 See the License for the specific language governing permissions and
 limitations under the License.
-->

# Agent guide for maven-changelog-plugin

This file is read by automated agents (security scanners, code
analyzers, AI assistants) operating on this repository.

## Security

Security model: [SECURITY.md](./SECURITY.md)

Agents that scan this repository should consult `SECURITY.md` and the
threat model it links before reporting issues.

## Compatibility

- The plugin runs on Maven 3.9.0 or later. `<prerequisites>` stays a literal
  `3.9.0`; `mavenVersion` (the latest 3.9.x) and `resolverVersion` (1.9.x)
  only set the compile-time API. Maven core artifacts are `provided`.
- The reports support Doxia 2 only, that is maven-site-plugin 3.20.0 or later;
  do not add code for Doxia 1 site plugins.
- `maven-reporting-api` stays on 4.0.0: maven-site-plugin 3.22 and older load
  that version. Dependabot ignores 4.1.0 and later.
- Dependabot also keeps Maven at 3.9.x, Resolver at 1.9.x, SLF4J at 1.7.x and
  Mockito at 4.x (Mockito 5 needs Java 11; the bytecode floor is Java 8).
- The plugin bundles the Maven SCM 2 providers for Git (`gitexe`), Mercurial,
  Subversion (`svnexe`) and local. Users add other providers as plugin
  dependencies and select them with `providerImplementations`.
- `SvnInfoCommandExpanded` under `org.apache.maven.plugins.changelog.scm`
  extends the `svnexe` provider to resolve a Subversion tag to a revision.

## How the reports work

- `ChangeLogReport` (goal `changelog`) gets the change sets from the SCM
  through Maven SCM's `ScmManager`, filters them with `includes` and
  `excludes`, and writes them to `target/changelog.xml`.
- `DeveloperActivityReport` and `FileActivityReport` extend it and render
  the same change sets differently.
- Every report reads `target/changelog.xml` back (`ChangeLog` and
  `ChangeLogHandler`) while it is younger than `outputXMLExpiration` minutes,
  so one build queries the SCM once. Offline builds need that file.
- File and revision links come from `displayFileDetailUrl`,
  `displayFileRevDetailUrl` and `displayChangeSetDetailUrl` with the
  `%FILE%` and `%REV%` tokens; without them, `generateLinks` builds
  ViewVC-style URLs from `<scm><url>`.
- The user documentation in `src/site/markdown` has one page per task under
  `examples/`. Pages ending in `.vm` are Velocity templates: use
  `${project.version}` for the plugin version, and write `$h2`/`$h3`
  (defined with `#set($h2 = '##')`) instead of `##`/`###` headings, which
  Velocity drops as comments.

## Coding

Use test-first programming. Before fixing a bug or implementing a feature,
write a test that exposes the bug and verify the test fails.

Before submitting a PR, run `mvn spotless:apply` to format the files, then
`mvn verify`. Run Spotless with JDK 17 or 21.

### Unit tests

Unit tests use JUnit 5 and the `@MojoTest` extension from
maven-plugin-testing-harness: `@InjectMojo(goal = ..., pom = ...)` loads a
POM from `src/test/plugin-configs/<goal>/`. SCM access goes through the stubs
in `src/test/java/.../changelog/stubs`, so the tests need no repository;
`ChangeSetsScmManagerStub` returns the change sets a test passes in.

Every report reuses `outputXML` while it is younger than
`outputXMLExpiration`, so a test that must reach the SCM or one of its error
paths points `outputXML` at its own, absent file (`useFreshOutputXml` in
`ChangeLogReportTest`); otherwise another test's cache hides the path.
Prefer a unit test: the integration test is for what only a real site build
shows.

### Integration tests

`mvn -P run-its verify` also runs `src/it/project-reporting-output-encoding`,
which builds a site with all three reports through the maven-site-plugin
version of the parent POM.

## Pull requests

PRs are squash- or rebase-merged. Release Drafter builds the release notes
from PR titles and labels, so the title is the release note: write it for
users, and label the PR (`bug`, `enhancement`, `documentation`,
`maintenance`, `build`, `dependencies`, `removed`, `breaking`).
