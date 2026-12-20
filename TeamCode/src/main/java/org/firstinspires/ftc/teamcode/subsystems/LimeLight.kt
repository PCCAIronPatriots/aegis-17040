package org.firstinspires.ftc.teamcode.subsystems

import com.qualcomm.hardware.limelightvision.LLResult
import com.qualcomm.hardware.limelightvision.LLResultTypes
import com.qualcomm.hardware.limelightvision.Limelight3A
import com.qualcomm.robotcore.hardware.HardwareMap
import org.firstinspires.ftc.robotcore.external.Telemetry
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit
import org.firstinspires.ftc.teamcode.Team

class LimeLight {
    companion object CameraConfig {
        /**
         * camera mounting "config" for limelight
         * - will be useful later for tuning
         */
        const val CAMERA_FORWARD_IN = 5.0
        const val CAMERA_SIDE_IN = 0.0
        const val CAMERA_UP_IN = 10.0
        const val CAMERA_ROLL_DEG = 0.0
        const val CAMERA_PITCH_DEG = 0.0
        const val CAMERA_YAW_DEG = 0.0
    }
    private lateinit var limelight: Limelight3A
    private val pipelineIndex: Int = 0
    private val tagAssignments =
        mutableMapOf<Int, TargetGroup>()
    var isAvailable = false

    enum class FieldSide { // Field sides
        SCORING,
        AUDIENCE,
    }
    data class GroupObservation(   // Average position of detected tags in robot space.
        val group: TargetGroup,
        val averageX: Double,
        val averageY: Double,
        val averageZ: Double,
        val visibleTagIds: List<Int>,
        val averageArea: Double,
        val averageTx: Double,
    )
    enum class TargetGroup( // Cell groups
        val alliance: Team,
        val side: FieldSide
    ) {
        RED_SCORING(Team.RED, FieldSide.SCORING),
        BLUE_SCORING(Team.BLUE, FieldSide.SCORING),
        RED_AUDIENCE(Team.RED, FieldSide.AUDIENCE),
        BLUE_AUDIENCE(Team.BLUE, FieldSide.AUDIENCE)
    }
    data class TagObservation( // info of EACH and EVERY tag
        val id: Int,
        val group: TargetGroup,
        val x: Double,
        val y: Double,
        val z: Double,
        val area: Double,
        val tx: Double
    )

    data class VisionResult(
        /**
         *  EVERYTHING the limelight sees - Valid tag?, detected tag(s) info, cells
         */
        val valid: Boolean,
        val tags: List<TagObservation>,
        val groups: List<GroupObservation>
    )

    fun start(hardwareMap: HardwareMap, telemetry: Telemetry) {
        try {
            limelight = hardwareMap.get(
                Limelight3A::class.java,
                "limelight"
            )

            configureDefaultTags()
            limelight.pipelineSwitch(pipelineIndex)
            limelight.start()
            isAvailable = true
        } catch (_: Exception) {
            isAvailable = false
        }
    }

    fun loop(team: Team?, telemetry: Telemetry) {
        if (!isAvailable) {
            telemetry.addData("Limelight", "OFFLINE")
            telemetry.update()
            return
        }
        try {
            val result = getResult()
            telemetry.addData("Limelight Valid", result.valid)

            if (result.valid) {
                val visibleTagIds = result.tags.joinToString(", ") { "${it.id} (${it.group})" }
                telemetry.addData("Visible Tags", visibleTagIds)

                for (groupObs in result.groups) {
                    telemetry.addData(
                        "Group ${groupObs.group}",
                        "Avg X: %.2f | Avg Y: %.2f | Avg Z: %.2f | Avg Tx: %.2f°".format(
                            groupObs.averageX,
                            groupObs.averageY,
                            groupObs.averageZ,
                            groupObs.averageTx
                        )
                    )
                }

                val best = getBestTarget(alliance = team)
                if (best != null) {
                    telemetry.addData("Best Target Group", best.group)
                    telemetry.addData("Best Avg Tx", "%.2f°".format(best.averageTx))
                }
            }
            telemetry.update()
        } catch (_: Exception) {
            isAvailable = false
        }
    }

    fun stop() {
        if (isAvailable && ::limelight.isInitialized) {
            try { limelight.stop() } catch (_: Exception) {}
        }
    }

    private fun configureDefaultTags() {
        /**
         * Cell Assignment of tags according to their ID
         */
        tagAssignments.clear()
        for (id in 30..33) {        // Red Scoring Tags: 30-33
            assignTag(id, TargetGroup.RED_SCORING)
        }
        for (id in 42..45) {        // Blue Scoring Tags: 42-45
            assignTag(id, TargetGroup.BLUE_SCORING)
        }
        for (id in 34..37) {        // Red Audience Tags: 34-37
            assignTag(id, TargetGroup.RED_AUDIENCE)
        }
        for (id in 38..41) {        // Blue Audience Tags: 38-41
            assignTag(id, TargetGroup.BLUE_AUDIENCE)
        }
    }

    fun assignTag(
        id: Int,
        group: TargetGroup
    ) {
        tagAssignments[id] = group
    }

    fun removeTag(id: Int) {
        tagAssignments.remove(id)
    }

    fun clearAssignments() {
        tagAssignments.clear()
    }

    fun getResult(): VisionResult { // read limelight results
        val result: LLResult =
            limelight.getLatestResult()
                ?: return emptyResult()
        if (!result.isValid()) {
            return emptyResult()
        }

        val observations = mutableListOf<TagObservation>()
        for (fiducial: LLResultTypes.FiducialResult    // Get EVERY visible AprilTag.
        in result.fiducialResults) {
            val tx = fiducial.targetXDegrees
            val id = fiducial.fiducialId
            val group = tagAssignments[id] ?: continue // Ignore tags that aren't assigned.

            // Prefer targetPoseRobotSpace; fallback to targetPoseCameraSpace if robot space is unconfigured (0,0,0)
            val robotPos = fiducial.targetPoseRobotSpace?.getPosition()?.toUnit(DistanceUnit.INCH)
            val position = if (robotPos != null && (robotPos.x != 0.0 || robotPos.y != 0.0 || robotPos.z != 0.0)) {
                robotPos
            } else {
                fiducial.targetPoseCameraSpace?.getPosition()?.toUnit(DistanceUnit.INCH) ?: continue
            }

            observations.add(
                TagObservation(
                    id = id,
                    group = group,
                    x = position.x,
                    y = position.y,
                    z = position.z,
                    area = fiducial.targetArea,
                    tx = tx,
                )
            )
        }

        val groupedTags = observations.groupBy {        // Group detections by their field location.
            it.group
        }

        val groupObservations = groupedTags.map { (group, tags) ->
            GroupObservation(
                group = group,
                averageX = tags.map { it.x }.average(),
                averageY = tags.map { it.y }.average(),
                averageZ = tags.map { it.z }.average(),
                visibleTagIds = tags.map { it.id },
                averageArea = tags.map { it.area }.average(),
                averageTx = tags.map { it.tx }.average()
            )
        }

        return VisionResult(
            valid = observations.isNotEmpty(),
            tags = observations,
            groups = groupObservations
        )
    }

    fun getBestTarget( // Returns the group with the most visible tags. (can be filtered by alliance)
        alliance: Team? = null
    ): GroupObservation? {
        return getResult().groups
            .filter {
                alliance == null ||
                        it.group.alliance == alliance
            }
            .maxWithOrNull(
                compareBy<GroupObservation> {
                    it.visibleTagIds.size
                }.thenBy {
                    it.averageArea
                }
            )
    }

    fun getTags( // returns tags pertaining to an alliance
        alliance: Team
    ): List<TagObservation> {
        return getResult().tags.filter {
            it.group.alliance == alliance
        }
    }

    fun getTags( // returns tags pertaining to a group
        group: TargetGroup
    ): List<TagObservation> {
        return getResult().tags.filter {
            it.group == group
        }
    }

    private fun emptyResult(): VisionResult {
        return VisionResult(
            valid = false,
            tags = emptyList(),
            groups = emptyList()
        )
    }
}