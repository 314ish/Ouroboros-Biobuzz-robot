package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.util.Range;

public class Turret {
    private final DcMotorEx motor;

    //needs tuning
    private static final double TICKS_PER_TURRET_REV = 1200.0;
    private static final double MIN_ANGLE_DEG = -150.0;
    private static final double MAX_ANGLE_DEG =  150.0;
    private static final int POSITION_TOLERANCE_TICKS = 12;

    public Turret(HardwareMap hardwareMap) {
        motor = hardwareMap.get(DcMotorEx.class, "turret");

        motor.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        motor.setTargetPosition(0);
        motor.setTargetPositionTolerance(POSITION_TOLERANCE_TICKS);
        motor.setMode(DcMotor.RunMode.RUN_TO_POSITION);
        motor.setPower(0.35); // test
    }

    public void aimAtAngleDegrees(double angleDeg) {
        double limitedAngle = Range.clip(angleDeg, MIN_ANGLE_DEG, MAX_ANGLE_DEG);

        int targetTicks = (int) Math.round(limitedAngle / 360.0 * TICKS_PER_TURRET_REV);

        motor.setTargetPosition(targetTicks);
        motor.setPower(0.35);
    }

    public boolean isAtTarget() {
        return Math.abs(motor.getTargetPosition() - motor.getCurrentPosition()) <= POSITION_TOLERANCE_TICKS;
    }

    public void stop() {
        motor.setPower(0);
    }
}
