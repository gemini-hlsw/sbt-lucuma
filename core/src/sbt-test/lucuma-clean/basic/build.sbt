import scala.concurrent.duration.*

ThisBuild / lucumaCleanArtifactsMinAge := 90.minutes

lazy val a = project.in(file("a"))

lazy val checkGenerated   = taskKey[Unit]("The workflow was written and reflects the settings")
lazy val checkNotUpstream = taskKey[Unit]("sbt-typelevel no longer owns clean.yml")
lazy val checkUpstream    = taskKey[Unit]("sbt-typelevel owns clean.yml again")

ThisBuild / checkGenerated := {
  val f = (ThisBuild / baseDirectory).value / ".github" / "workflows" / "clean.yml"
  if (!f.exists) sys.error(s"$f was not written")
  val text = IO.read(f)
  List(
    "name: Clean",
    "on: push",
    "actions: write",
    "'90 minutes ago'",
    "select(.created_at < "
  ).foreach(s => if (!text.contains(s)) sys.error(s"missing from the workflow: $s"))
}

ThisBuild / checkNotUpstream := {
  if ((ThisBuild / githubWorkflowIncludeClean).value)
    sys.error("sbt-typelevel would still write clean.yml")
}

ThisBuild / checkUpstream := {
  if (!(ThisBuild / githubWorkflowIncludeClean).value)
    sys.error("sbt-typelevel would not write clean.yml")
}
