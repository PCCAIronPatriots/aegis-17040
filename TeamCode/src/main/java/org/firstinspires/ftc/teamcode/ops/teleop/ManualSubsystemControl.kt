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
         * Initialize Chosen Subsystems safely (try-catch prevents crashing if a device is unavailable)
         */
        if (driveEnabled) {
            try { drive.start(hardwareMap, telemetry) } catch (e: Exception) { driveEnabled = false; telemetry.addData("Drive Error", e.message) }
        }
        if (intakeEnabled) {
            try { intake.start(hardwareMap, telemetry) } catch (e: Exception) { intakeEnabled = false; telemetry.addData("Intake Error", e.message) }
        }
        if (launchEnabled) {
            try { launch.start(hardwareMap, telemetry) } catch (e: Exception) { launchEnabled = false; telemetry.addData("Launch Error", e.message) }
        }
        if (turretEnabled) {
            try { turret.start(hardwareMap) } catch (e: Exception) { turretEnabled = false; telemetry.addData("Turret Error", e.message) }
        }
        if (limeyEnabled) {
            try { limey.start(hardwareMap, telemetry) } catch (e: Exception) { limeyEnabled = false; telemetry.addData("Limelight Error", e.message) }
        }
    }

    override fun loop() {
        /**
         * Control Chosen Subsystems safely
         */
        enabledSubsystemsTelemetry()

        if (driveEnabled) {
            try { drive.loop(gamepad1, telemetry) } catch (e: Exception) { driveEnabled = false; telemetry.addData("Drive Error", e.message) }
        }
        if (intakeEnabled) {
            try { intake.loop(gamepad1, telemetry) } catch (e: Exception) { intakeEnabled = false; telemetry.addData("Intake Error", e.message) }
        }
        if (launchEnabled) {
            try { launch.loop(gamepad1, telemetry) } catch (e: Exception) { launchEnabled = false; telemetry.addData("Launch Error", e.message) }
        }
        if (limeyEnabled) {
            try { limey.loop(team, telemetry) } catch (e: Exception) { limeyEnabled = false; telemetry.addData("Limelight Error", e.message) }
        }
        if (turretEnabled && limeyEnabled) {
            try {
                limey.getBestTarget(team)?.let {
                    turret.loop(it.averageTx, isValid = true)
                } ?: turret.loop(0.0, isValid = false)
            } catch (e: Exception) {
                turretEnabled = false
                telemetry.addData("Turret Loop Error", e.message)
            }
        }
        if (turretEnabled) {
            try { turret.telemetry(telemetry) } catch (_: Exception) {}
        }
    }
}