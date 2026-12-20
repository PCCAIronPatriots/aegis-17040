package org.firstinspires.ftc.teamcode.subsystems

import com.qualcomm.robotcore.hardware.CRServo
import com.qualcomm.robotcore.hardware.DcMotor
import com.qualcomm.robotcore.hardware.DcMotorEx
import com.qualcomm.robotcore.hardware.DcMotorSimple
import com.qualcomm.robotcore.hardware.HardwareMap
import com.qualcomm.robotcore.util.ElapsedTime
import com.qualcomm.robotcore.util.Range
import org.firstinspires.ftc.robotcore.external.Telemetry
import kotlin.math.abs
import org.firstinspires.ftc.teamcode.Constants


class Turret {
    private var turret: CRServo? = null
    var isAvailable = false

    private var kP = Constants.limeKP // this is around 0.0001 (configurable in dashboard)
    private var kD = Constants.limeKD // this is around 0.00001 (configurable in dashboard)
    private var goalX = 0
    private var lastError = 0.0
    private val angleTolerance = 0.2
    private var power = 0.0
    private val timer = ElapsedTime()
    val maxPower = Constants.MAX_TURRET_ROTATION_SPEED

    fun start(hardwareMap: HardwareMap) {
        try {
            /** if servo: */
            turret = hardwareMap.get(CRServo::class.java, "turret")
            turret?.direction = DcMotorSimple.Direction.REVERSE
            isAvailable = true
        } catch (_: Exception) {
            isAvailable = false
        }
    }

    fun setkP(newKP : Double) {
        kP = newKP
    }

    fun getkP() : Double{
        return kP
    }

    fun setkD(newKD : Double) {
        kD = newKD
    }

    fun getkD() : Double {
        return kD
    }

    fun resetTime() {
        timer.reset()
    }

    fun loop(tx : Double, isValid : Boolean) {
        if (!isAvailable) return

        val deltaTime = timer.seconds()
        timer.reset()

        if (!isValid) {
            try { turret?.power = 0.0 } catch (_: Exception) {}
            lastError = 0.0
            return
        }

        val error = goalX - tx
        val pTerm = error * kP
        var dTerm = 0.0

        if (deltaTime > 0) {
             dTerm = ((error - lastError) / deltaTime) * kD
        }

        power = if (abs(error) < angleTolerance) {
            0.0
        } else {
            Range.clip(pTerm + dTerm, -maxPower, maxPower)
        }

        try {
            turret?.power = power
        } catch (_: Exception) {
            isAvailable = false
        }
        lastError = error
    }

    fun telemetry(telemetry: Telemetry) {
        if (isAvailable && turret != null) {
            telemetry.addLine("TurretSetRotationSpeed: ${power * 100}%")
            telemetry.addLine("CurTurretPower: ${(turret?.power ?: 0.0) * 100}%")
        } else {
            telemetry.addLine("Turret: OFFLINE")
        }
    }
}