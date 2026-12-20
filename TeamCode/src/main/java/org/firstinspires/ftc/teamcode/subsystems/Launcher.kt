package org.firstinspires.ftc.teamcode.subsystems

import com.qualcomm.robotcore.hardware.DcMotor
import com.qualcomm.robotcore.hardware.DcMotorEx
import com.qualcomm.robotcore.hardware.DcMotorSimple
import com.qualcomm.robotcore.hardware.Gamepad
import com.qualcomm.robotcore.hardware.HardwareMap
import com.qualcomm.robotcore.hardware.PIDFCoefficients
import org.firstinspires.ftc.robotcore.external.Telemetry
import org.firstinspires.ftc.teamcode.Constants

class Launcher(private val windmill: Windmill = Windmill()) {
    private var launcher: DcMotorEx? = null
    var isAvailable = false
    val tDZ = Constants.TriggerDeadZone

    /**
     * Returns the current velocity of the launcher motor.
     */
    fun getCurV(): Double = launcher?.velocity ?: 0.0


    /**
     * Configures the launcher motor and initializes the associated windmill safely.
     */
    fun init(hardware: HardwareMap) {
        windmill.init(hardware)
        try {
            launcher = hardware.get(DcMotorEx::class.java, "launcher")
            launcher?.direction = DcMotorSimple.Direction.FORWARD
            launcher?.setPIDFCoefficients(
                DcMotor.RunMode.RUN_USING_ENCODER,
                PIDFCoefficients(40.0, 0.0, 0.0, 12.5)
            )
            launcher?.zeroPowerBehavior = DcMotor.ZeroPowerBehavior.BRAKE
            isAvailable = true
        } catch (_: Exception) {
            isAvailable = false
        }
    }

    /**
     * Sets the launcher velocity as a percentage of maximum power.
     */
    fun setVInP(power: Double) { // set launcher velocity in percentage of power
        if (!isAvailable) return
        try {
            launcher?.velocity = (Constants.LAUNCHER_TICK_PER_REVOLUTION * 100 * power * Constants.LauncherSetSpeed)
        } catch (_: Exception) {
            isAvailable = false
        }
    }

    /**
     * Controls launcher and windmill operations based on gamepad trigger inputs.
     */
    fun control(gamepad1: Gamepad) { //gamepad control
        windmill.autoRun(getCurV())
        if (!isAvailable) return
        val power = if (gamepad1.right_trigger > tDZ && gamepad1.left_trigger < tDZ) {
            1.0
        } else if (gamepad1.left_trigger > tDZ && gamepad1.right_trigger < tDZ) {
            -1.0
        } else {
            0.0
        }
        setVInP(power)
    }

    /**
     * Runs the launcher at full shooting speed and triggers the windmill.
     */
    fun shoot() {
        setVInP(1.0)
        windmill.autoRun(getCurV())
    }

    /**
     * Stops both the launcher and the windmill.
     */
    fun stop() {
        setVInP(0.0)
        windmill.run(0.0)
    }

    /**
     * Reports launcher power, actual RPM, and set RPM via telemetry.
     */
    fun telem(telemetry: Telemetry) {
        if (isAvailable && launcher != null) {
            val launcherRPM: Double = (getCurV() / 28 * 60)
            val launcherSetRPM: Double = (Constants.LauncherSetSpeed * 6000)

            telemetry.addData("LauncherPower: ", launcher?.power)
            telemetry.addData("LauncherRPM: ", launcherRPM)
            telemetry.addData("LauncherSetRPM: ", launcherSetRPM)
        } else {
            telemetry.addData("Launcher:", "OFFLINE")
        }
    }

    /**
     * Returns true if the right trigger exceeds the dead zone threshold.
     */
    fun rTrigStat(gamepad1: Gamepad) : Boolean {
        return gamepad1.right_trigger > tDZ
    }

    /**
     * Returns true if the left trigger exceeds the dead zone threshold.
     */
    fun lTrigStat(gamepad1: Gamepad) : Boolean {
        return gamepad1.left_trigger > tDZ
    }

    fun start(hardwareMap: HardwareMap, telemetry: Telemetry) {
        init(hardwareMap)
        telem(telemetry)
    }

    fun loop(gamepad1: Gamepad, telemetry: Telemetry) {
        control(gamepad1)
        telem(telemetry)
    }
}