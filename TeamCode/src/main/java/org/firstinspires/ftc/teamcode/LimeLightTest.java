/*
package org.firstinspires.ftc.teamcode;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import java.util.Arrays;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

@TeleOp(name="Limelight Test", group="Test")
public class LimeLightTest extends LinearOpMode {
    private LimeLight limeLight;


    @Override
    public void runOpMode() throws InterruptedException {
        // Initialize the LimeLight camera
        limeLight = new LimeLight(hardwareMap);

        waitForStart();

        while (opModeIsActive()) {
            // Update the latest Limelight pose
            limeLight.getLLPose();

            // Get X and Y values
            double x = limeLight.getX();
            double y = limeLight.getY();

            double heading = limeLight.getHeading();


            // Example: print to telemetry
            telemetry.addData("X Position:", x);
            telemetry.addData("Y Position:", y);
            telemetry.addData("Heading:", heading);
            telemetry.update();

            sleep(100); // slow down loop a bit
        }
    }
}
*/