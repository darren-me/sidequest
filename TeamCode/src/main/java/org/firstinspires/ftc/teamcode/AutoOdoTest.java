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
            auto.driveForward(this,500,0.6);
            auto.strafe(this,500,0.6);
            auto.driveForward(this,-500,0.6);
            auto.strafe(this,-500,0.6);
            /*
            for (int i = 0; i < 4 && opModeIsActive(); i++) {
                telemetry.addData("Step", "Driving side %d", i + 1);
                telemetry.update();

                // Drive forward 500 mm
                auto.driveForward(this, 5000, 0.65);


                telemetry.addData("Step", "Turn right 90°");
                telemetry.update();

                auto.Turn(this, -90.0, 0.3);

            }

            telemetry.addLine("Square path complete!");
            telemetry.update();*/
        }
    }
}
