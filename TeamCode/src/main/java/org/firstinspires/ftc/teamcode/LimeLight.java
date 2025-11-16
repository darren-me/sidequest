package org.firstinspires.ftc.teamcode;

import android.util.Log;
import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.util.RobotLog;

import org.firstinspires.ftc.robotcore.external.navigation.Pose3D;

public class LimeLight {
    public Limelight3A limelight;
    private Pose3D botpose;
    public double timeStamp;
    public double xPosition;
    public double yPosition;
    public double zPosition;
    public double distance;
    public double heading;
    public double xOffset = 0;
    public double yOffset = 0;


    public LimeLight(HardwareMap hardwareMap) {
        limelight = hardwareMap.get(Limelight3A.class, "limelight");
        limelight.pipelineSwitch(0); // Pipeline 0 is for AprilTag
        /*
         * Starts polling for data. If you neglect to call start(), getLatestResult() will return null.
        */
        limelight.start();
    }

    public void getLLPose() {
        LLResult result = limelight.getLatestResult();

        if (result != null) {
            // Access general information
            botpose = result.getBotpose();
            timeStamp = System.nanoTime() * 1e-9;
            // Convert from meters to inches and apply offsets
            xPosition = (botpose.getPosition().x * 100 / 2.54) + xOffset; // meters to inches
            yPosition = (botpose.getPosition().y * 100 / 2.54) + yOffset;
            zPosition = (botpose.getPosition().z * 100 / 2.54);
            heading = Math.toRadians(botpose.getOrientation().getYaw()); // degrees to radians

            RobotLog.d("LLCam-CC", "Pose3d X=" + botpose.getPosition().x
                    + " Y=" + botpose.getPosition().y
                    + " YAW=" + botpose.getOrientation().getYaw());
            RobotLog.d("LLCam-CC", "Pose2D X=" + xPosition
                    + " Y=" + yPosition + " H=" + heading);
        } else {
            // Set to invalid values when no result
            xPosition = yPosition = heading = Double.NaN;
        }
    }
    public double getDistance(double tyDegrees){
        // calculate distance through trigonometry
        // tan (25 + ty) = 14/horizontal distance
        // horizontal distance = 14/tan(25 + ty)
        // d = 14/tan(25+ty)
        LLResult result = limelight.getLatestResult();
        if (result == null || !result.isValid()) {
            return Double.NaN;
        }

        double ty = result.getTy();  // vertical angle
        double cameraHeight = 16.0;     // inches
        double apriltagHeight = 30.0;     // inches
        double cameraPitch = 0;      // degrees the camera is tilted upward

        double angle = Math.toRadians(cameraPitch + ty);
        return (apriltagHeight - cameraHeight) / Math.tan(angle);
    }
    // Helper methods to access pose data
    public double getX() {
        return xPosition;
    }
    public double getY() {
        return yPosition;
    }
    public double getHeading() {
        return heading;
    }
    public boolean hasValidPose() {
        return !Double.isNaN(xPosition) && !Double.isNaN(yPosition);
    }
    
    public void setOffsets(double xOffset, double yOffset) {
        this.xOffset = xOffset;
        this.yOffset = yOffset;
    }
}
