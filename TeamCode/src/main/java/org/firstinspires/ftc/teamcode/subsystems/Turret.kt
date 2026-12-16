package org.firstinspires.ftc.teamcode.subsystems

import com.qualcomm.robotcore.hardware.CRServo
import com.qualcomm.robotcore.hardware.DcMotor
import com.qualcomm.robotcore.hardware.DcMotorEx
import com.qualcomm.robotcore.hardware.DcMotorSimple
// import com.qualcomm.robotcore.hardware.DigitalChannel
import com.qualcomm.robotcore.hardware.HardwareMap
import com.qualcomm.robotcore.util.ElapsedTime
import com.qualcomm.robotcore.util.Range
import org.firstinspires.ftc.robotcore.external.Telemetry
import kotlin.math.abs
import org.firstinspires.ftc.teamcode.Constants


class Turret {
    private lateinit var turret: CRServo
    // private lateinit var limitSwitch: DigitalChannel
    private var kP = Constants.limeKP // this is around 0.0001 (configurable in dashboard)
    private var kD = Constants.limeKD // this is around 0.00001 (configurable in dashboard)
    private var goalX = 0
    private var lastError = 0.0
    private val angleTolerance = 0.2
    private var power = 0.0
    // private var blockedDirection = 0.0 // 1.0 = positive direction blocked, -1.0 = negative direction blocked
    private val timer = ElapsedTime()
    val maxPower = Constants.MAX_TURRET_ROTATION_SPEED

    // val isLimitTriggered: Boolean
    //     get() = !limitSwitch.state

    fun start(hardwareMap: HardwareMap) {
        /** if servo: */
        turret = hardwareMap.get(CRServo::class.java, "turret")
        turret.direction = DcMotorSimple.Direction.REVERSE
        /**  if motor:
        turret = hardwareMap.get(DcMotorEx::class.java, "turret")
        turret.mode = DcMotor.RunMode.RUN_WITHOUT_ENCODER
        turret.zeroPowerBehavior = DcMotor.ZeroPowerBehavior.BRAKE
        turret.direction = DcMotorSimple.Direction.REVERSE
          */
        // limitSwitch = hardwareMap.get(DigitalChannel::class.java, "turretLimit")
        // limitSwitch.mode = DigitalChannel.Mode.INPUT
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
        val deltaTime = timer.seconds()
        timer.reset()

        if (!isValid) {
            turret.power = 0.0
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

        /*
        // Check magnetic limit sensor
        if (isLimitTriggered) {
            // Register which direction hit the magnetic sensor limit
            if (power > 0) {
                blockedDirection = 1.0
            } else if (power < 0) {
                blockedDirection = -1.0
            }
        } else {
            // Clear blocked direction once sensor opens again
            blockedDirection = 0.0
        }

        // If trying to drive into the blocked direction, force rotation to the opposite side
        if (blockedDirection > 0 && power >= 0) {
            power = -maxPower
        } else if (blockedDirection < 0 && power <= 0) {
            power = maxPower
        }
        */

        turret.power = power
        lastError = error
    }

    fun telemetry(telemetry: Telemetry) {
        telemetry.addLine("TurretSetRotationSpeed: ${turret.power * 100}%")
        telemetry.addLine("CurTurretPower: ${turret.power * 100}%")
        /*
        telemetry.addLine("LimitTriggered: $isLimitTriggered")
        if (blockedDirection != 0.0) {
            telemetry.addLine("TurretLimitBlockedDir: ${if (blockedDirection > 0) 
                "RIGHT (+)" else "LEFT (-)"} -> Reversing to opposite side")
        }
        */
    }
}