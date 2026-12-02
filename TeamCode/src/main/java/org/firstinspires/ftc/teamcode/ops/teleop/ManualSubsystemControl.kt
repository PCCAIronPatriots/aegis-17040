package org.firstinspires.ftc.teamcode.ops.teleop

import com.qualcomm.robotcore.eventloop.opmode.OpMode
import com.qualcomm.robotcore.eventloop.opmode.TeleOp
import org.firstinspires.ftc.teamcode.Team
import org.firstinspires.ftc.teamcode.subsystems.Drive
import org.firstinspires.ftc.teamcode.subsystems.Intake
import org.firstinspires.ftc.teamcode.subsystems.Launcher
import org.firstinspires.ftc.teamcode.subsystems.Turret
import org.firstinspires.ftc.teamcode.subsystems.limelight.LimeLight

@TeleOp
class ManualSubsystemControl : OpMode() {
    val team : Team = Team.BLUE /** Selected Team */
    /**
     * Subsystem Components (Objects)
     */
    var launch = Launcher() // this includes the windmill
    var intake = Intake()
    var drive = Drive()
    var turret = Turret()
    var limey = LimeLight()
    /**
     *  Subsystem Memory
     */
    var driveEnabled = false
    var launchEnabled = false
    var intakeEnabled = false
    var turretEnabled = false
    var limeyEnabled = false
    /**
     *  Gamepad Key Bindings
     */
    val driveInitKey = gamepad1.dpad_up
    val launchInitKey = gamepad1.dpad_left
    val intakeInitKey = gamepad1.dpad_right
    val turretInitKey = gamepad1.dpad_down
    val limeyInitKey = gamepad1.y

    override fun init() {
        /**
         * Choose Enabled Subsystems
         */
        if (driveInitKey) driveEnabled = !intakeEnabled
        if (intakeInitKey) intakeEnabled = !intakeEnabled
        if (launchInitKey) launchEnabled = !launchEnabled
        if (turretInitKey) turretEnabled = !turretEnabled
        if (limeyInitKey) limeyEnabled = !limeyEnabled
    }

    override fun start() {
        /**
         * Initialize Chosen Subsystems
         */
        if (driveEnabled) drive.start(hardwareMap, telemetry)
        if (intakeEnabled) intake.start(hardwareMap, telemetry)
        if (launchEnabled) launch.start(hardwareMap, telemetry)
        if (turretEnabled) turret.start(hardwareMap)
        if (limeyEnabled) limey.start(hardwareMap, telemetry)
    }
    override fun loop() {
        /**!
         * Control Chosen Subsystems
         */
        if (driveEnabled) drive.loop(gamepad1, telemetry)
        if (intakeEnabled) intake.loop(gamepad1, telemetry)
        if (launchEnabled) launch.loop(gamepad1, telemetry)
        if (turretEnabled && limeyEnabled) {
            turret.loop(limey.getBestTarget(team)!!.averageTx, limey.getResult().valid)
            limey.loop(team, telemetry)
        }
    }
}