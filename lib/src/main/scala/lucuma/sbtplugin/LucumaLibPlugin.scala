// Copyright (c) 2016-2026 Association of Universities for Research in Astronomy, Inc. (AURA)
// For license information see LICENSE or https://opensource.org/licenses/BSD-3-Clause

package lucuma.sbtplugin

import org.typelevel.sbt.*
import org.typelevel.sbt.gha.GenerativePlugin.autoImport.*
import sbt.*

object LucumaLibPlugin extends AutoPlugin {

  override def requires = TypelevelCiReleasePlugin && LucumaPlugin && LucumaScalafmtPlugin

  override def trigger = allRequirements

  override def buildSettings =
    LucumaPlugin.commandAliasSettings(List("mimaReportBinaryIssues")) ++ Seq(
      githubWorkflowPublish := gitHubPackagesPublish +: githubWorkflowPublish.value
    )

  // Runs before the Sonatype publish so a release is usable without waiting for Central.
  private val gitHubPackagesPublish = WorkflowStep.Sbt(
    List(
      s"""set every publishTo := Some("GitHub Package Registry" at "${LucumaPlugin.GitHubPackagesUrl}/$${{ github.repository }}")""",
      "+publish"
    ),
    name = Some("Publish to GitHub Packages"),
    cond = Some("startsWith(github.ref, 'refs/tags/v')"),
    continueOnError = true
  )

}
