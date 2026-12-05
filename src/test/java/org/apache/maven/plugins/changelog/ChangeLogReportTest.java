/*
 * Licensed to the Apache Software Foundation (ASF) under one
 * or more contributor license agreements.  See the NOTICE file
 * distributed with this work for additional information
 * regarding copyright ownership.  The ASF licenses this file
 * to you under the Apache License, Version 2.0 (the
 * "License"); you may not use this file except in compliance
 * with the License.  You may obtain a copy of the License at
 *
 *   http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing,
 * software distributed under the License is distributed on an
 * "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY
 * KIND, either express or implied.  See the License for the
 * specific language governing permissions and limitations
 * under the License.
 */
package org.apache.maven.plugins.changelog;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;

import org.apache.maven.api.di.Provides;
import org.apache.maven.api.plugin.testing.InjectMojo;
import org.apache.maven.api.plugin.testing.MojoTest;
import org.apache.maven.model.Developer;
import org.apache.maven.plugin.MojoExecutionException;
import org.apache.maven.plugins.changelog.stubs.ChangeSetsScmManagerStub;
import org.apache.maven.plugins.changelog.stubs.FailedScmManagerStub;
import org.apache.maven.plugins.changelog.stubs.MavenProjectStub;
import org.apache.maven.plugins.changelog.stubs.ScmManagerStub;
import org.apache.maven.plugins.changelog.stubs.ScmManagerWithHostStub;
import org.apache.maven.project.MavenProject;
import org.apache.maven.scm.ChangeFile;
import org.apache.maven.scm.ChangeSet;
import org.apache.maven.scm.manager.ScmManager;
import org.junit.jupiter.api.Test;

import static org.apache.maven.api.plugin.testing.MojoExtension.getBasedir;
import static org.apache.maven.api.plugin.testing.MojoExtension.getVariableValueFromObject;
import static org.apache.maven.api.plugin.testing.MojoExtension.setVariableValueToObject;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * @author Edwin Punzalan
 */
@MojoTest
class ChangeLogReportTest extends AbstractChangeLogReportTest {
    private ScmManager scmManager = new ScmManagerStub();

    @Provides
    @SuppressWarnings("unused")
    private MavenProject providesMavenProject() {
        return new MavenProjectStub();
    }

    @Test
    @InjectMojo(goal = "changelog", pom = "src/test/plugin-configs/changelog/no-source-plugin-config.xml")
    void testNoSource(ChangeLogReport mojo) throws Exception {
        setVariableValueToObject(mojo, "manager", scmManager);

        executeReport(mojo);

        File outputDir = getVariableValueFromObject(mojo, "outputDirectory");

        File outputHtml = new File(outputDir, "changelog.html");

        assertTrue(outputHtml.exists(), outputHtml.getAbsolutePath() + " not generated!");

        assertTrue(outputHtml.length() > 0, outputHtml.getAbsolutePath() + " is empty!");
    }

    @Test
    @InjectMojo(goal = "changelog", pom = "src/test/plugin-configs/changelog/min-plugin-config.xml")
    void testMinConfig(ChangeLogReport mojo) throws Exception {
        executeMojo(mojo);
    }

    @Test
    @InjectMojo(goal = "changelog", pom = "src/test/plugin-configs/changelog/min-plugin-config.xml")
    void testFailedChangelog(ChangeLogReport mojo) throws Exception {
        scmManager = new FailedScmManagerStub();
        useFreshOutputXml(mojo, "failed");

        MojoExecutionException e = assertThrows(MojoExecutionException.class, () -> executeMojo(mojo));
        assertEquals("Command failed.", e.getCause().getCause().getMessage(), "Test thrown exception");
    }

    @Test
    @InjectMojo(goal = "changelog", pom = "src/test/plugin-configs/changelog/cached-plugin-config.xml")
    void testUsageOfCachedXml(ChangeLogReport mojo) throws Exception {
        File cacheFile = new File(getBasedir(), "src/test/changelog-xml/min-changelog.xml");
        cacheFile.setLastModified(System.currentTimeMillis());

        setVariableValueToObject(mojo, "outputXML", cacheFile);

        executeMojo(mojo);
    }

    @Test
    @InjectMojo(goal = "changelog", pom = "src/test/plugin-configs/changelog/inv-type-plugin-config.xml")
    void testTypeException(ChangeLogReport mojo) throws Exception {
        MojoExecutionException e = assertThrows(MojoExecutionException.class, () -> executeMojo(mojo));
        assertTrue(
                e.getCause().getMessage().startsWith("The type parameter has an invalid value: invalid."),
                "Test thrown exception");
    }

    @Test
    @InjectMojo(goal = "changelog", pom = "src/test/plugin-configs/changelog/tag-plugin-config.xml")
    void testTagType(ChangeLogReport mojo) throws Exception {
        executeMojo(mojo);
    }

    @Test
    @InjectMojo(goal = "changelog", pom = "src/test/plugin-configs/changelog/tags-plugin-config.xml")
    void testTagsType(ChangeLogReport mojo) throws Exception {
        executeMojo(mojo);
    }

    @Test
    @InjectMojo(goal = "changelog", pom = "src/test/plugin-configs/changelog/inv-date-plugin-config.xml")
    void testDateException(ChangeLogReport mojo) throws Exception {
        useFreshOutputXml(mojo, "invalid-date");

        MojoExecutionException e = assertThrows(MojoExecutionException.class, () -> executeMojo(mojo));
        assertTrue(
                e.getCause().getCause().getMessage().startsWith("Please use this date pattern: "),
                "Test thrown exception");
    }

    @Test
    @InjectMojo(goal = "changelog", pom = "src/test/plugin-configs/changelog/date-plugin-config.xml")
    void testDateType(ChangeLogReport mojo) throws Exception {
        executeMojo(mojo);
    }

    @Test
    @InjectMojo(goal = "changelog", pom = "src/test/plugin-configs/changelog/dates-plugin-config.xml")
    void testDatesType(ChangeLogReport mojo) throws Exception {
        executeMojo(mojo);
    }

    @Test
    @InjectMojo(goal = "changelog", pom = "src/test/plugin-configs/changelog/hosted-plugin-config.xml")
    void testScmRepositoryWithHost(ChangeLogReport mojo) throws Exception {
        scmManager = new ScmManagerWithHostStub();
        executeMojo(mojo);
    }

    @Test
    @InjectMojo(goal = "changelog", pom = "src/test/plugin-configs/changelog/hosted-with-settings-plugin-config.xml")
    void testScmRepositoryWithHostFromSettings(ChangeLogReport mojo) throws Exception {
        scmManager = new ScmManagerWithHostStub();
        executeMojo(mojo);
    }

    @Test
    @InjectMojo(goal = "changelog", pom = "src/test/plugin-configs/changelog/no-scm-plugin-config.xml")
    void testNoScmConnection(ChangeLogReport mojo) throws Exception {
        useFreshOutputXml(mojo, "no-scm");

        MojoExecutionException e = assertThrows(MojoExecutionException.class, () -> executeMojo(mojo));
        assertEquals(
                "SCM Connection is not set.", e.getCause().getCause().getCause().getMessage(), "Test thrown exception");
    }

    @Test
    @InjectMojo(
            goal = "changelog",
            pom = "src/test/plugin-configs/changelog/dont-display-file-and-rev-info-plugin-config.xml")
    void testDontDisplayFileAndRevInfo(ChangeLogReport mojo) throws Exception {
        File cacheFile = new File(getBasedir(), "src/test/changelog-xml/min-changelog.xml");
        cacheFile.setLastModified(System.currentTimeMillis());

        setVariableValueToObject(mojo, "outputXML", cacheFile);
        String html = executeMojo(mojo, true);

        assertFalse(html.contains("file.extension"));
        assertFalse(html.contains("file2.extension"));
        assertFalse(html.contains(" v 1"));
        assertFalse(html.contains(" v 2"));
        assertFalse(html.contains(" v 3"));
        assertFalse(html.contains(" v 4"));
    }

    @Test
    @InjectMojo(
            goal = "changelog",
            pom = "src/test/plugin-configs/changelog/display-file-and-rev-info-explicitly-plugin-config.xml")
    void testDisplayFileAndRevInfoExplicitly(ChangeLogReport mojo) throws Exception {
        File cacheFile = new File(getBasedir(), "src/test/changelog-xml/min-changelog.xml");
        cacheFile.setLastModified(System.currentTimeMillis());

        setVariableValueToObject(mojo, "outputXML", cacheFile);
        String html = executeMojo(mojo, true);

        assertTrue(html.contains("file.extension"));
        assertTrue(html.contains("file2.extension"));
        assertTrue(html.contains("v 1"));
        assertTrue(html.contains("v 2"));
        assertTrue(html.contains("v 3"));
        assertTrue(html.contains("v 4"));
    }

    @Test
    @InjectMojo(goal = "changelog", pom = "src/test/plugin-configs/changelog/min-plugin-config.xml")
    void testOutputEncodingIsWrittenToChangelogXml(ChangeLogReport mojo) throws Exception {
        setVariableValueToObject(mojo, "outputEncoding", "ISO-8859-1");

        assertChangelogXmlEncoding(mojo, "ISO-8859-1");
    }

    @Test
    @InjectMojo(goal = "changelog", pom = "src/test/plugin-configs/changelog/min-plugin-config.xml")
    void testOutputEncodingDefaultsToUtf8(ChangeLogReport mojo) throws Exception {
        // what Maven injects when project.reporting.outputEncoding is not set
        setVariableValueToObject(mojo, "outputEncoding", null);

        assertChangelogXmlEncoding(mojo, "UTF-8");
    }

    private void assertChangelogXmlEncoding(ChangeLogReport mojo, String expected) throws Exception {
        // own file, so that the cached changelog.xml of the other tests is left alone
        File outputXML = new File(getBasedir(), "target/encoding-test/changelog-" + expected + ".xml");
        Files.deleteIfExists(outputXML.toPath());
        setVariableValueToObject(mojo, "outputXML", outputXML);

        setVariableValueToObject(mojo, "manager", scmManager);
        setVariableValueToObject(mojo, "basedir", new File(getBasedir(), "src/main/java"));
        executeReport(mojo);

        String changelogXml = new String(Files.readAllBytes(outputXML.toPath()), expected);
        assertTrue(
                changelogXml.startsWith("<?xml version=\"1.0\" encoding=\"" + expected + "\"?>"),
                "Wrong encoding attribute in changelog.xml: " + changelogXml);
    }

    @Test
    @InjectMojo(goal = "changelog", pom = "src/test/plugin-configs/changelog/min-plugin-config.xml")
    void testProviderImplementationsAreApplied(ChangeLogReport mojo) throws Exception {
        ScmManagerStub manager = new ScmManagerStub();
        scmManager = manager;
        useFreshOutputXml(mojo, "provider-implementations");
        setVariableValueToObject(mojo, "providerImplementations", Collections.singletonMap("svn", "javasvn"));

        executeMojo(mojo);

        assertEquals(Collections.singletonMap("svn", "javasvn"), manager.getProviderImplementations());
    }

    @Test
    @InjectMojo(goal = "changelog", pom = "src/test/plugin-configs/changelog/min-plugin-config.xml")
    void testIncludesAndExcludesFilterTheChangeSets(ChangeLogReport mojo) throws Exception {
        scmManager = new ChangeSetsScmManagerStub(
                changeSet(
                        "Change the sources",
                        "jdoe",
                        "1",
                        "src/main/java/a/Foo.java",
                        "src/main/java/a/FooParser.java"),
                changeSet("Change the readme", "jdoe", "2", "README.md"));
        useFreshOutputXml(mojo, "filters");
        setVariableValueToObject(mojo, "includes", new String[] {"src/main/**"});
        setVariableValueToObject(mojo, "excludes", new String[] {"**/*Parser.java"});

        executeMojo(mojo);

        File outputXML = getVariableValueFromObject(mojo, "outputXML");
        String changelogXml = new String(Files.readAllBytes(outputXML.toPath()), StandardCharsets.UTF_8);
        assertTrue(changelogXml.contains("src/main/java/a/Foo.java"), changelogXml);
        assertFalse(changelogXml.contains("FooParser.java"), changelogXml);
        assertFalse(changelogXml.contains("README.md"), changelogXml);
        assertFalse(changelogXml.contains("Change the readme"), "a change set without files is dropped");
    }

    @Test
    @InjectMojo(goal = "changelog", pom = "src/test/plugin-configs/changelog/min-plugin-config.xml")
    void testIssueIdsAreLinkedToJiraByDefault(ChangeLogReport mojo) throws Exception {
        scmManager = new ChangeSetsScmManagerStub(changeSet("MCHANGELOG-79 Support tags", "jdoe", "1", "a.txt"));
        useFreshOutputXml(mojo, "jira-links");

        String html = executeMojo(mojo, true);

        assertTrue(html.contains("href=\"https://issues.apache.org/jira/browse/MCHANGELOG-79\""), html);
    }

    @Test
    @InjectMojo(goal = "changelog", pom = "src/test/plugin-configs/changelog/min-plugin-config.xml")
    void testIssueIdPatternLinksOnlyTheMatch(ChangeLogReport mojo) throws Exception {
        scmManager = new ChangeSetsScmManagerStub(
                changeSet("Fix the dates (#42), see other-org/other-repo#7", "jdoe", "1", "a.txt"));
        useFreshOutputXml(mojo, "github-links");
        // the pattern the documentation recommends for GitHub squash merges
        setVariableValueToObject(mojo, "issueIDRegexPattern", "(?<=\\(#)\\d+(?=\\))");
        setVariableValueToObject(mojo, "issueLinkUrl", "https://github.com/o/r/pull/%ISSUE%");

        String html = executeMojo(mojo, true);

        assertTrue(html.contains("(#<a href=\"https://github.com/o/r/pull/42\">42</a>)"), html);
        assertFalse(html.contains("/pull/7"), html);
    }

    @Test
    @InjectMojo(goal = "changelog", pom = "src/test/plugin-configs/changelog/min-plugin-config.xml")
    void testLinkTemplatesReplaceTheTokens(ChangeLogReport mojo) throws Exception {
        ChangeSet changeSet = changeSet("Change", "jdoe", "abc123", "src/main/java/a/Foo.java");
        // a file without a revision is linked through displayFileDetailUrl
        changeSet.addFile(new ChangeFile("README.md"));
        scmManager = new ChangeSetsScmManagerStub(changeSet);
        useFreshOutputXml(mojo, "link-templates");
        setVariableValueToObject(mojo, "displayFileDetailUrl", "https://github.com/o/r/blob/main/%FILE%");
        setVariableValueToObject(mojo, "displayFileRevDetailUrl", "https://github.com/o/r/blob/%REV%/%FILE%");
        setVariableValueToObject(mojo, "displayChangeSetDetailUrl", "https://github.com/o/r/commit/%REV%");

        String html = executeMojo(mojo, true);

        assertTrue(html.contains("href=\"https://github.com/o/r/blob/abc123/src/main/java/a/Foo.java\""), html);
        assertTrue(html.contains("href=\"https://github.com/o/r/commit/abc123\""), html);
        assertTrue(html.contains("href=\"https://github.com/o/r/blob/main/README.md\""), html);
    }

    @Test
    @InjectMojo(goal = "changelog", pom = "src/test/plugin-configs/changelog/min-plugin-config.xml")
    void testDevelopersAreLinkedToTheTeamPage(ChangeLogReport mojo) throws Exception {
        scmManager = new ChangeSetsScmManagerStub(changeSet("Change", "jdoe", "1", "a.txt"));
        useFreshOutputXml(mojo, "team-links");
        Developer developer = new Developer();
        developer.setId("jdoe");
        developer.setName("John Doe");
        setVariableValueToObject(mojo, "developers", Collections.singletonList(developer));

        String html = executeMojo(mojo, true);

        assertTrue(html.contains("<a href=\"team.html#jdoe\">John Doe</a>"), html);
    }

    @Test
    @InjectMojo(goal = "changelog", pom = "src/test/plugin-configs/changelog/min-plugin-config.xml")
    void testSkipDisablesTheReport(ChangeLogReport mojo) throws Exception {
        assertTrue(mojo.canGenerateReport());

        setVariableValueToObject(mojo, "skip", true);

        assertFalse(mojo.canGenerateReport());
    }

    private static ChangeSet changeSet(String comment, String author, String revision, String... files) {
        List<ChangeFile> changeFiles = new ArrayList<>();
        for (String file : files) {
            changeFiles.add(new ChangeFile(file, revision));
        }
        return new ChangeSet(new Date(), comment, author, changeFiles);
    }

    /**
     * Points the report at its own, absent changelog.xml, so that it queries the SCM stub instead of a cache
     * another test left behind.
     */
    private static void useFreshOutputXml(ChangeLogReport mojo, String name) throws Exception {
        File outputXML = new File(getBasedir(), "target/changelog-test/" + name + "/changelog.xml");
        Files.deleteIfExists(outputXML.toPath());
        setVariableValueToObject(mojo, "outputXML", outputXML);
    }

    private void executeMojo(ChangeLogReport mojo) throws Exception {
        executeMojo(mojo, false);
    }

    private String executeMojo(ChangeLogReport mojo, boolean withOutput) throws Exception {
        setVariableValueToObject(mojo, "manager", scmManager);

        // use current directory project as basedir
        setVariableValueToObject(mojo, "basedir", new File(getBasedir(), "src/main/java"));

        executeReport(mojo);

        File outputXML = getVariableValueFromObject(mojo, "outputXML");

        String encoding = getVariableValueFromObject(mojo, "outputEncoding");

        assertTrue(outputXML.exists(), "Test if changelog.xml is created");

        String changelogXml = new String(Files.readAllBytes(outputXML.toPath()), StandardCharsets.UTF_8);

        assertTrue(
                changelogXml.startsWith("<?xml version=\"1.0\" encoding=\"" + encoding + "\"?>"),
                "Test for xml header");

        assertTrue(changelogXml.endsWith("</changelog>"), "Test for xml footer");

        File outputDir = getVariableValueFromObject(mojo, "outputDirectory");

        File outputHtml = new File(outputDir, "changelog.html");

        assertTrue(outputHtml.exists(), outputHtml.getAbsolutePath() + " not generated!");

        assertTrue(outputHtml.length() > 0, outputHtml.getAbsolutePath() + " is empty!");

        if (!withOutput) {
            return null;
        }

        return new String(Files.readAllBytes(outputHtml.toPath()));
    }
}
