package org.firstinspires.ftc.teamcode.teleOp;

import com.pedropathing.drivetrain.DrivePowers;
import com.pedropathing.follower.Follower;
import com.pedropathing.follower.ManualDrive;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.manager.DataStorage;
import org.firstinspires.ftc.teamcode.manager.VelocityManager;
import org.firstinspires.ftc.teamcode.pedro.Constants;

@TeleOp(name = "main")
public class MainTeleOp extends OpMode {

    private Follower follower;

    @Override
    public void init() {
        follower = Constants.create(hardwareMap); // TODO: the field centric will not work until tuned
    }

    public void start() {
        if (DataStorage.autoEndPose.equals(Pose.zero())) {
            // when the auto does not run, the robot will need to update position using the April tags
        } else {
            // store the alliance color in another class
            follower.setPose(DataStorage.autoEndPose);
            follower.update();
        }
    }

    @Override
    public void loop() {
        DrivePowers powers = ManualDrive.fieldCentric(
                -gamepad1.left_stick_y,
                gamepad1.left_stick_x,
                gamepad1.right_stick_x,
                follower.pose().heading()
        );



        VelocityManager.velocityX = follower.velocity().vx;
        VelocityManager.velocityY = follower.velocity().vy;

        follower.manual(powers);
        follower.update();

        telemetry.addData("X velocity", VelocityManager.velocityX);
        telemetry.addData("Y velocity", VelocityManager.velocityY);
        telemetry.update();

    }
}
