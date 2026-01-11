package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import org.firstinspires.ftc.robotcore.external.navigation.Pose3D;

@TeleOp(name = "Limelight Sanity Check", group = "Sensor")
public class LimeLightTest extends LinearOpMode {

    private Limelight3A limelight;

    @Override
    public void runOpMode() throws InterruptedException {
        // make sure the device is named "limelight" in config
        limelight = hardwareMap.get(Limelight3A.class, "limelight");

        limelight.pipelineSwitch(0); // Pipeline 0 (check on website)
        limelight.start();

        telemetry.setMsTransmissionInterval(11); // update screen faster

        telemetry.addLine("Waiting for start...");
        telemetry.update();

        waitForStart();

        while (opModeIsActive()) {
            LLResult result = limelight.getLatestResult();

            // check if we actually see a tag
            if (result != null && result.isValid()) {

                // 3. get the Raw Data (meters)
                Pose3D botpose = result.getBotpose();
                double rawX = botpose.getPosition().x;
                double rawY = botpose.getPosition().y;
                double heading = botpose.getOrientation().getYaw();

                // 4. CONVERT TO INCHES
                double x_inches = rawX * 39.3701;
                double y_inches = rawY * 39.3701;

                // 5. display to screen
                telemetry.addLine("--- ROBOT LOCATION ---");
                telemetry.addData("X (Inches)", "%.2f", x_inches);
                telemetry.addData("Y (Inches)", "%.2f", y_inches);
                telemetry.addData("Heading", "%.2f deg", heading);

                telemetry.addLine("\n--- DEBUG ---");
                telemetry.addData("Target ID", result.getTa()); // how big the tag is

            } else {
                telemetry.addData("Status", "Searching for AprilTags...");
            }

            telemetry.update();
        }

        limelight.stop();
    }
}