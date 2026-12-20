package org.firstinspires.ftc.teamcode.subsystems

import com.qualcomm.robotcore.hardware.CRServo
import com.qualcomm.robotcore.hardware.DcMotor
import com.qualcomm.robotcore.hardware.DcMotorSimple
import com.qualcomm.robotcore.hardware.Gamepad
import com.qualcomm.robotcore.hardware.HardwareMap
import org.firstinspires.ftc.robotcore.external.Telemetry

class Intake {
    private var intakeMotor: DcMotor? = null
    private var rIS: CRServo? = null
    var isAvailable = false

    /**
     * Initializes the intake hardware components safely.
     */
    fun init(hardwareMap: HardwareMap) {
        try {
            intakeMotor = hardwareMap.get(DcMotor::class.java, "intakeMotor")
            intakeMotor?.direction = DcMotorSimple.Direction.FORWARD

            rIS = hardwareMap.get(CRServo::class.java, "rIS")
            rIS?.direction = DcMotorSimple.Direction.FORWARD

            isAvailable = true
        } catch (_: Exception) {
            isAvailable = false
        }
    }

    /**
     * Controls intake motor and servo power based on gamepad bumper inputs.
     */
    fun run(gamepad1: Gamepad) {
        if (!isAvailable) return
        try {
            val intakePower = if (gamepad1.left_bumper && !gamepad1.right_bumper) {
                -1.0
            } else if (gamepad1.right_bumper && !gamepad1.left_bumper) {
                1.0
            } else {
                0.0
            }
            intakeMotor?.power = intakePower
            rIS?.power = intakePower
        } catch (_: Exception) {
            isAvailable = false
        }
    }

    /**
     * Outputs current intake telemetry data.
     */
    fun telem(telemetry: Telemetry) {
        if (isAvailable && intakeMotor != null) {
            telemetry.addData("IntakeMotorPower:", intakeMotor?.power)
        } else {
            telemetry.addData("Intake:", "OFFLINE")
        }
    }

    fun start(hardwareMap: HardwareMap, telemetry: Telemetry) {
        init(hardwareMap)
        telem(telemetry)
    }

    fun loop(gamepad1: Gamepad, telemetry: Telemetry) {
        run(gamepad1)
        telem(telemetry)
    }
}