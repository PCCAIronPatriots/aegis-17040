package org.firstinspires.ftc.teamcode.ops.teleop

import com.qualcomm.robotcore.eventloop.opmode.OpMode
import com.qualcomm.robotcore.eventloop.opmode.TeleOp
import org.firstinspires.ftc.teamcode.Team
import org.firstinspires.ftc.teamcode.subsystems.Drive
import org.firstinspires.ftc.teamcode.subsystems.Intake
import org.firstinspires.ftc.teamcode.subsystems.Launcher
import org.firstinspires.ftc.teamcode.subsystems.Turret
import org.firstinspires.ftc.teamcode.subsystems.LimeLight

@TeleOp(name = "ManualSubsystemControl")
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

    fun initToggleTelemetry() {
        telemetry.addLine("DriveInitToggle: DpadUp")
        telemetry.addLine("LauncherInitToggle: DpadLeft")
        telemetry.addLine("IntakeInitToggle: DpadRight")
        telemetry.addLine("TurretInitToggle: DpadDown")
        telemetry.addLine("LimeInitToggle: Y")
    }

    fun border() {
        telemetry.addLine("=================")
    }

    fun enabledSubsystems() {
        telemetry.addLine("DriveEnabled: $driveEnabled")
        telemetry.addLine("LauncherEnabled: $launchEnabled")
        telemetry.addLine("IntakeEnabled: $intakeEnabled")
        telemetry.addLine("TurretEnabled: $turretEnabled")
        telemetry.addLine("LimeEnabled: $limeyEnabled")
    }

    override fun init() {
        /**
         *  required init override (there's nothing here)
         */
    }

    override fun init_loop() {
        /**
         * Choose Enabled Subsystems
         */
        if (driveInitKey) driveEnabled = !intakeEnabled
        if (intakeInitKey) intakeEnabled = !intakeEnabled
        if (launchInitKey) launchEnabled = !launchEnabled
        if (turretInitKey) turretEnabled = !turretEnabled
        if (limeyInitKey) limeyEnabled = !limeyEnabled
        initToggleTelemetry()
        border()
        enabledSubsystems()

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
        /**
         * Control Chosen Subsystems
         */
        enabledSubsystems()
        if (driveEnabled) drive.loop(gamepad1, telemetry)
        if (intakeEnabled) intake.loop(gamepad1, telemetry)
        if (launchEnabled) launch.loop(gamepad1, telemetry)
        if (turretEnabled && limeyEnabled) {
            turret.loop(limey.getBestTarget(team)!!.averageTx, limey.getResult().valid)
        }
        if (limeyEnabled) limey.loop(team, telemetry)
    }
}