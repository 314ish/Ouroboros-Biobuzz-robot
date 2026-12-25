package org.firstinspires.ftc.teamcode;

import android.util.Size;

import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.robotcore.external.hardware.camera.WebcamName;
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.vision.VisionPortal;
import org.firstinspires.ftc.vision.apriltag.AprilTagClusterDetection;
import org.firstinspires.ftc.vision.apriltag.AprilTagDetection;
import org.firstinspires.ftc.vision.apriltag.AprilTagProcessor;

import java.util.ArrayList;
import java.util.List;

public class CameraTagging {
    private AprilTagProcessor tagProcessor;
    private VisionPortal visionPortal;
    private Telemetry telemetry;
    private final List<AprilTagClusterDetection> detectedClusters = new ArrayList<>();

    public void init(HardwareMap hardwareMap, Telemetry telemetry) {
        this.telemetry = telemetry;

        tagProcessor = new AprilTagProcessor.Builder()
                .setDrawTagID(true)
                .setDrawTagOutline(true)
                .setDrawAxes(true)
                .setDrawCubeProjection(true)
                .setOutputUnits(DistanceUnit.CM, AngleUnit.DEGREES)
                .build();

        visionPortal = new VisionPortal.Builder()
                .setCamera(hardwareMap.get(WebcamName.class, "webcam"))
                .setCameraResolution(new Size(640, 480))
                .addProcessor(tagProcessor)
                .build();
    }

    public void update() {
        detectedClusters.clear();

        if (tagProcessor == null) {
            return;
        }

        for (AprilTagDetection detection : tagProcessor.getDetections()) {
            if (detection instanceof AprilTagClusterDetection) {
                detectedClusters.add((AprilTagClusterDetection) detection);
            }
        }
    }

    public List<AprilTagClusterDetection> getDetectedClusters() {
        return new ArrayList<>(detectedClusters);
    }

    /** Returns the detected cluster with this metadata name, or null if not found. */
    public AprilTagClusterDetection getClusterByName(String requestedName) {
        if (requestedName == null) {
            return null;
        }

        for (AprilTagClusterDetection cluster : detectedClusters) {
            if (cluster.metadata != null
                    && requestedName.equals(cluster.metadata.name)) {
                return cluster;
            }
        }

        return null;
    }

    public void displayClusterTelemetry(AprilTagClusterDetection cluster) {
        if (telemetry == null || cluster == null || cluster.metadata == null) {
            return;
        }

        telemetry.addLine("Cluster: " + cluster.metadata.name);
        telemetry.addData("Visible", "%.0f%%", cluster.percentClusterFound * 100.0);

        if (cluster.ftcPose != null) {
            telemetry.addData("XYZ (cm)",
                    "%.2f, %.2f, %.2f",
                    cluster.ftcPose.x,
                    cluster.ftcPose.y,
                    cluster.ftcPose.z);

            telemetry.addData("Pitch/Roll/Yaw (deg)",
                    "%.2f, %.2f, %.2f",
                    cluster.ftcPose.pitch,
                    cluster.ftcPose.roll,
                    cluster.ftcPose.yaw);

            telemetry.addData("Range/Bearing/Elevation",
                    "%.2f cm, %.2f deg, %.2f deg",
                    cluster.ftcPose.range,
                    cluster.ftcPose.bearing,
                    cluster.ftcPose.elevation);
        }
    }

    public void stop() {
        if (visionPortal != null) {
            visionPortal.close();
            visionPortal = null;
        }

        tagProcessor = null;
        detectedClusters.clear();
    }
}
