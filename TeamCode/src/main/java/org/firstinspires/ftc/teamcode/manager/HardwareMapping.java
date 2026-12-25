package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.hardware.rev.RevBlinkinLedDriver;
import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.hardware.ServoImplEx;
import com.qualcomm.robotcore.hardware.VoltageSensor;
import com.qualcomm.robotcore.hardware.IMU;
import com.qualcomm.hardware.rev.RevHubOrientationOnRobot;

public class HardwareMapping {
    private DcMotor frontLeftDrive;
    private DcMotor frontRightDrive;
    private DcMotor backLeftDrive;
    private DcMotor backRightDrive;
    private Servo Flapper;
    private Servo right_intake_servo;
    private Servo LeftFlower;
    private Servo RightFlower;
    private CRServo windmillServo;
    private DcMotor intake;
    private DcMotorEx left_launcher;
    private DcMotorEx right_launcher;
    private VoltageSensor voltageSensor;
    private GoBildaPinpointDriver pinpoint;
    private IMU imu;
    public HardwareMapping(HardwareMap hardwareMap) {
        frontLeftDrive  = hardwareMap.get(DcMotor.class, "left_front_drive");
        backLeftDrive   = hardwareMap.get(DcMotor.class, "left_back_drive");
        frontRightDrive = hardwareMap.get(DcMotor.class, "right_front_drive");
        backRightDrive  = hardwareMap.get(DcMotor.class, "right_back_drive");

        frontLeftDrive.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        backLeftDrive.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        frontRightDrive.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        backRightDrive.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        intake = hardwareMap.get(DcMotor.class, "intake");
        Flapper = hardwareMap.get(Servo.class, "flapper");
        right_intake_servo = hardwareMap.get(Servo.class, "right_intake_servo");
        LeftFlower = hardwareMap.get(Servo.class, "LeftFlower");
        RightFlower = hardwareMap.get(Servo.class, "RightFlower");
        windmillServo = hardwareMap.get(CRServo.class, "windmillServo");

        pinpoint = hardwareMap.get(GoBildaPinpointDriver.class, "pinpoint");

        left_launcher = (DcMotorEx) hardwareMap.get(DcMotor.class, "left_launcher");
        right_launcher = (DcMotorEx) hardwareMap.get(DcMotor.class, "right_launcher");
        left_launcher.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        right_launcher.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        left_launcher.setDirection(DcMotorSimple.Direction.REVERSE);
        voltageSensor = hardwareMap.get(VoltageSensor.class, "Control Hub");

        frontLeftDrive.setDirection(DcMotorSimple.Direction.FORWARD);
        backLeftDrive.setDirection(DcMotorSimple.Direction.FORWARD);
        frontRightDrive.setDirection(DcMotorSimple.Direction.REVERSE);
        backRightDrive.setDirection(DcMotorSimple.Direction.REVERSE);
        LeftFlower.setDirection(Servo.Direction.REVERSE);
        RightFlower.setDirection(Servo.Direction.REVERSE);

    }

    //getter
    public DcMotor getFrontLeftDrive() {
        return frontLeftDrive;
    }

    public DcMotor getFrontRightDrive() {
        return frontRightDrive;
    }

    public DcMotor getBackLeftDrive() {
        return backLeftDrive;
    }

    public DcMotor getBackRightDrive() {
        return backRightDrive;
    }

    public Servo getFlapper() { return Flapper; }

    public Servo getRightIntakeServo() {
        return right_intake_servo;
    }
    public Servo getLeftFlower() { return LeftFlower; }
    public Servo getRightFlower() { return RightFlower; }

    public CRServo getWindmillServo() {
        return windmillServo;
    }

    public DcMotor getIntake() {
        return intake;
    }

    public DcMotorEx getLeftLauncher() {
        return left_launcher;
    }

    public DcMotorEx getRightLauncher() {
        return right_launcher;
    }

    public VoltageSensor getVoltageSensor() {
        return voltageSensor;
    }
    public GoBildaPinpointDriver getPinpointDriver() {
        return pinpoint;
    }

}
