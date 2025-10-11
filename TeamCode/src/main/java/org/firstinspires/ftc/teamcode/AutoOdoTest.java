package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;

@Autonomous(name="SquareTest", group="Test")
public class AutoOdoTest extends LinearOpMode {

    private BasicAutoFunctions auto;

    
    @Override
    public void runOpMode() throws InterruptedException {
        auto = new BasicAutoFunctions(hardwareMap);

        telemetry.addLine("Initialized. Waiting for start...");
        telemetry.update();

        waitForStart();

        if (opModeIsActive()) {
            // reset odometry/IMU at the start of autonomous
            auto.resetOdo();
            sleep(200);
            

            // Repeat 4 times to form a square
            for (int i = 0; i < 4 && opModeIsActive(); i++) {
                telemetry.addData("Step", "Driving side %d", i + 1);
                telemetry.update();

                // Drive forward 500 mm
                auto.driveForward(this, 500.0, 0.65);

                sleep(120);

                telemetry.addData("Step", "Turn right 90°");
                telemetry.update();

                auto.turn(this, -90.0, 0.3);

                sleep(120);
            }

            telemetry.addLine("Square path complete!");
            telemetry.update();
        }
    }
}
