package org.firstinspires.ftc.teamcode.subsystems

import com.pedropathing.follower.Follower
import com.pedropathing.follower.ManualDrive
import com.pedropathing.math.Pose
import com.qualcomm.robotcore.hardware.DcMotorEx
import com.qualcomm.robotcore.hardware.DcMotorSimple
import com.qualcomm.robotcore.hardware.Gamepad
import com.qualcomm.robotcore.hardware.HardwareMap
import org.firstinspires.ftc.robotcore.external.Telemetry
import org.firstinspires.ftc.teamcode.pedro.Constants

class Drive {
    private var follower: Follower? = null
    private var isFollowerAvailable = false

    // Direct motor fallback if Pinpoint / Follower fails
    private var leftFront: DcMotorEx? = null
    private var rightFront: DcMotorEx? = null
    private var leftBack: DcMotorEx? = null
    private var rightBack: DcMotorEx? = null
    private var isDirectDriveAvailable = false

    fun init(hardwareMap: HardwareMap) {
        try {
            follower = Constants.create(hardwareMap)
            follower?.setPose(Pose(0.0, 0.0, 0.0))
            isFollowerAvailable = true
        } catch (_: Exception) {
            isFollowerAvailable = false
            initDirectMotors(hardwareMap)
        }
    }

    private fun initDirectMotors(hardwareMap: HardwareMap) {
        leftFront = runCatching { hardwareMap.get(DcMotorEx::class.java, "leftFront") }.getOrNull()
        rightFront = runCatching { hardwareMap.get(DcMotorEx::class.java, "rightFront") }.getOrNull()
        leftBack = runCatching { hardwareMap.get(DcMotorEx::class.java, "leftBack") }.getOrNull()
        rightBack = runCatching { hardwareMap.get(DcMotorEx::class.java, "rightBack") }.getOrNull()

        leftFront?.direction = DcMotorSimple.Direction.REVERSE
        leftBack?.direction = DcMotorSimple.Direction.REVERSE
        rightFront?.direction = DcMotorSimple.Direction.FORWARD
        rightBack?.direction = DcMotorSimple.Direction.FORWARD

        isDirectDriveAvailable = (leftFront != null || rightFront != null || leftBack != null || rightBack != null)
    }

    fun run(gamepad1: Gamepad) {
        if (isFollowerAvailable && (follower != null)) {
            ManualDrive.driveOrHold(
                follower!!,
                -gamepad1.left_stick_y.toDouble() * org.firstinspires.ftc.teamcode.Constants.ChassisSpeed,
                -gamepad1.left_stick_x.toDouble() * org.firstinspires.ftc.teamcode.Constants.ChassisSpeed,
                -gamepad1.right_stick_x.toDouble() * org.firstinspires.ftc.teamcode.Constants.ChassisSpeed,
            )
            follower!!.update()
        } else if (isDirectDriveAvailable) {
            // Direct Mecanum Drive Fallback
            val y = -gamepad1.left_stick_y.toDouble() * org.firstinspires.ftc.teamcode.Constants.ChassisSpeed
            val x = gamepad1.left_stick_x.toDouble() * org.firstinspires.ftc.teamcode.Constants.ChassisSpeed
            val rx = gamepad1.right_stick_x.toDouble() * org.firstinspires.ftc.teamcode.Constants.ChassisSpeed

            leftFront?.power = y + x + rx
            leftBack?.power = y - x + rx
            rightFront?.power = y - x - rx
            rightBack?.power = y + x - rx
        }
    }

    fun telemetry(telemetry: Telemetry) {
        if (isFollowerAvailable && (follower != null)) {
            telemetry.addData("X", follower!!.pose().x())
            telemetry.addData("Y", follower!!.pose().y())
            telemetry.addData("Heading", Math.toDegrees(follower!!.pose().heading()))
            telemetry.addData("Follower Mode", follower!!.mode())
        } else if (isDirectDriveAvailable) {
            telemetry.addData("Drive Mode", "DIRECT MECANUM FALLBACK (Pinpoint Offline)")
        } else {
            telemetry.addData("Drive Mode", "OFFLINE")
        }
    }

    fun start(hardwareMap: HardwareMap, telemetry: Telemetry) {
        init(hardwareMap)
        telemetry(telemetry)
    }

    fun loop(gamepad1: Gamepad, telemetry: Telemetry) {
        run(gamepad1)
        telemetry(telemetry)
    }
}