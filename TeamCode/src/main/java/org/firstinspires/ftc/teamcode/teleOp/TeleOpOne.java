package org.firstinspires.ftc.teamcode;

import com.pedropathing.drivetrain.DrivePowers;
import com.pedropathing.follower.Follower;
import com.pedropathing.follower.ManualDrive;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.hardware.VoltageSensor;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.pedro.Constants;
import org.firstinspires.ftc.vision.apriltag.AprilTagClusterDetection;

@TeleOp(name = "TeleOpOne", group = "StarterBot")
public class TeleOpOne extends LinearOpMode {

    @Override
    public void runOpMode() {
        HardwareMapping robotHardware = new HardwareMapping(hardwareMap);
        CameraTagging cameraTagging = new CameraTagging();

        DcMotor front_left_drive = robotHardware.getFrontLeftDrive();
        DcMotor front_right_drive = robotHardware.getFrontRightDrive();
        DcMotor back_left_drive = robotHardware.getBackLeftDrive();
        DcMotor back_right_drive = robotHardware.getBackRightDrive();

        Servo Flapper = robotHardware.getFlapper();
        Servo rightIntakeServo = robotHardware.getRightIntakeServo();
        Servo LeftFlower = robotHardware.getLeftFlower();
        //Servo RightFlower = robotHardware.getRightFlower();
        CRServo windmillServo = robotHardware.getWindmillServo();

        DcMotor intake = robotHardware.getIntake();
        DcMotorEx left_launcher = robotHardware.getLeftLauncher();
        DcMotorEx right_launcher = robotHardware.getRightLauncher();
        VoltageSensor voltageSensor = robotHardware.getVoltageSensor();

        Follower follower;

        //flapper
        boolean flapperPulseActive = false;
        //final double FLAPPER_INTERVAL_SECONDS = 1.5;
        //final double FLAPPER_PULSE_SECONDS = 0.1;

        ElapsedTime flapperTimer = new ElapsedTime();

        double TARGETSPEED = 1140;
        final double NOMINAL_VOLTAGE = 12.0;

        //intake stuffs
        int flowerShovelIsOutCount = 1;
        boolean flowerIsOut = false;

        //tuning
        double tunedP = 5.9;
        double tunedF = 14.6;

        PIDFCoefficients pidfCoefficients = new PIDFCoefficients(tunedP, 0, 0, tunedF);

        left_launcher.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, pidfCoefficients);
        right_launcher.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, pidfCoefficients);

        rightIntakeServo.setDirection(Servo.Direction.REVERSE);
        cameraTagging.init(hardwareMap, telemetry);

        telemetry.addData("Status", "Ready");
        telemetry.update();

        try {
            waitForStart();

            flapperTimer.reset();
            Flapper.setPosition(0.17);
            follower = Constants.create(hardwareMap);

            while (opModeIsActive()) {
                double currentVoltage = voltageSensor.getVoltage();
                follower.update();

                if (currentVoltage <= 0) {
                    currentVoltage = NOMINAL_VOLTAGE;
                }

                double voltageScaleFactor = NOMINAL_VOLTAGE / currentVoltage;
                double adjustedF = tunedF * voltageScaleFactor + 0.5;
                double adjustedP = tunedP * voltageScaleFactor + 1;

                PIDFCoefficients dynamicPIDF = new PIDFCoefficients(adjustedP, 0, 0, adjustedF);

                left_launcher.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, dynamicPIDF);
                right_launcher.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, dynamicPIDF);

                //drive
                DrivePowers powers = ManualDrive.fieldCentric(
                        -gamepad1.left_stick_y,
                        gamepad1.left_stick_x,
                        gamepad1.right_stick_x,
                        follower.pose().heading()
                );

                follower.manual(powers);

                //change targetspeed
                if (gamepad2.dpadLeftWasPressed()) {
                    TARGETSPEED = 1140;
                }

                if (gamepad2.dpadRightWasPressed()) {
                    TARGETSPEED = 1750;
                }

                left_launcher.setVelocity(TARGETSPEED);
                right_launcher.setVelocity(TARGETSPEED);


                //shoot
                double currentSpeed = left_launcher.getVelocity();

                if (gamepad1.right_bumper && currentSpeed >= TARGETSPEED * 0.95) {
                    windmillServo.setPower(1);
                } else {
                    windmillServo.setPower(0);
                }

                //flower intake
                //if (gamepad1.leftBumperWasPressed()) {
                //flowerShovelIsOutCount++;
                //}

                //if (flowerShovelIsOutCount % 2 == 0) {
                //rightIntakeServo.setPosition(1.0);
                //} else {
                //rightIntakeServo.setPosition(0.30);
                //}

                //intek
                if (gamepad1.leftBumperWasPressed()) {
                    flowerShovelIsOutCount++;
                }

                if (flowerShovelIsOutCount % 2 == 0) {
                    LeftFlower.setPosition(0.035);
                } else {
                    LeftFlower.setPosition(0.5);
                }

                boolean flowerButtonActive = flowerShovelIsOutCount % 2 == 0;
                boolean intakeRequested = gamepad1.right_trigger > 0.1 || flowerButtonActive;

                if (intakeRequested) {
                    intake.setPower(1);
                } else {
                    intake.setPower(0);
                }


                //flappy
                if (!gamepad1.right_bumper) {
                    if (flapperPulseActive) {
                        Flapper.setPosition(0.17);
                        flapperPulseActive = false;
                    }
                    flapperTimer.reset();
                } else {
                    if (gamepad1.rightBumperWasPressed() && !flapperPulseActive) {
                        Flapper.setPosition(0.17);
                        flapperPulseActive = true;
                        flapperTimer.reset();
                    }

                    //if (flapperPulseActive && flapperTimer.seconds() >= FLAPPER_PULSE_SECONDS) {
                    //Flapper.setPosition(0.15);
                    //flapperPulseActive = false;
                    //flapperTimer.reset();
                    //} else if (!flapperPulseActive && flapperTimer.seconds() >= FLAPPER_INTERVAL_SECONDS) {
                    //Flapper.setPosition(0.0);
                    //flapperPulseActive = true;
                    //flapperTimer.reset();
                    //}
                }



                //update
                cameraTagging.update();
                Pose pose = follower.pose();

                for (AprilTagClusterDetection cluster : cameraTagging.getDetectedClusters()) {
                    cameraTagging.displayClusterTelemetry(cluster);
                }

                //telem
                telemetry.addData("Left Flower Power", "%.2f", LeftFlower.getPosition());
                //telemetry.addData("Right Flower Power", "%.2f", RightFlower.getPosition());
                telemetry.addData("Windmill Power", "%.2f", windmillServo.getPower());
                telemetry.addData("Main Intake Power", "%.2f", intake.getPower());
                telemetry.addLine();

                telemetry.addData("Right Intake Position", "%.2f", rightIntakeServo.getPosition());
                telemetry.addData("Launcher Left Velocity", "%.2f", left_launcher.getVelocity());
                telemetry.addData("Launcher Right Velocity", "%.2f", right_launcher.getVelocity());
                telemetry.addData("Target Velocity", "%.2f", TARGETSPEED);
                telemetry.addData("Battery Voltage", "%.2f", voltageSensor.getVoltage());
                telemetry.addLine();


                telemetry.addData("Robot X (in)", pose.x());
                telemetry.addData("Robot Y (in)", pose.y());
                telemetry.addData("Heading (deg)", Math.toDegrees(pose.heading()));
                telemetry.update();
                idle();
            }
        } finally {
            cameraTagging.stop();
            windmillServo.setPower(0);
            intake.setPower(0);
            left_launcher.setPower(0);
            right_launcher.setPower(0);
        }
    }
}
