package org.firstinspires.ftc.teamcode.subsystems

import com.qualcomm.robotcore.hardware.CRServo
import com.qualcomm.robotcore.hardware.DcMotorSimple
import com.qualcomm.robotcore.hardware.HardwareMap
import org.firstinspires.ftc.teamcode.Constants

class Windmill {
    private var windmill: CRServo? = null
    var isAvailable = false

    /**
     * Sets raw power to the windmill servo safely.
     */
    fun run(power: Double) {
        if (!isAvailable) return
        try {
            windmill?.power = power
        } catch (_: Exception) {
            isAvailable = false
        }
    }

    /**
     * Initializes the windmill CRServo hardware safely.
     */
    fun init(hardware: HardwareMap) {
        try {
            windmill = hardware.get(CRServo::class.java, "windmill")
            windmill?.direction = DcMotorSimple.Direction.FORWARD
            isAvailable = true
        } catch (_: Exception) {
            isAvailable = false
        }
    }

    /**
     * Automatically operates the windmill based on launcher velocity thresholds.
     */
    fun autoRun(currentVelocity: Double) {
        if (!isAvailable) return
        val windmillThreshold = (Constants.LAUNCHER_SET_VELOCITY * (Constants.WindmillThresholdValue / 100.0))
        if (currentVelocity > windmillThreshold) {
            run(1.0)
        } else if (currentVelocity <= -windmillThreshold) {
            run(-1.0)
        } else {
            run(0.0)
        }
    }
}