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
     *  Gamepad Previous States (for edge detection toggle)
     */
    private var prevDpadUp = false
    private var prevDpadLeft = false
    private var prevDpadRight = false
    private var prevDpadDown = false
    private var prevY = false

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

    fun enabledSubsystemsTelemetry() {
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
        if (gamepad1.dpad_up && !prevDpadUp) driveEnabled = !driveEnabled
        if (gamepad1.dpad_left && !prevDpadLeft) launchEnabled = !launchEnabled
        if (gamepad1.dpad_right && !prevDpadRight) intakeEnabled = !intakeEnabled
        if (gamepad1.dpad_down && !prevDpadDown) turretEnabled = !turretEnabled
        if (gamepad1.y && !prevY) limeyEnabled = !limeyEnabled

        prevDpadUp = gamepad1.dpad_up
        prevDpadLeft = gamepad1.dpad_left
        prevDpadRight = gamepad1.dpad_right
        prevDpadDown = gamepad1.dpad_down
        prevY = gamepad1.y

        initToggleTelemetry()
        border()
        enabledSubsystemsTelemetry()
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
        enabledSubsystemsTelemetry()
        if (driveEnabled) drive.loop(gamepad1, telemetry)
        if (intakeEnabled) intake.loop(gamepad1, telemetry)
        if (launchEnabled) launch.loop(gamepad1, telemetry)
        if (limeyEnabled) limey.loop(team, telemetry)
        if (turretEnabled && limeyEnabled) {
            limey.getBestTarget(team)?.let {
                turret.loop(it.averageTx, isValid = true)
            } ?: turret.loop(0.0, isValid = false)
        }
        if (turretEnabled) turret.telemetry(telemetry)
    }
}