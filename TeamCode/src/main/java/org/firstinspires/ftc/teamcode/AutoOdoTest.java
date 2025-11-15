package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;

@Autonomous(name="SquareTest", group="Test")
public class AutoOdoTest extends LinearOpMode {

    private BasicAutoFunctions auto;

    @Override
    public void runOpMode() throws InterruptedException {
        auto = new BasicAutoFunctions(hardwareMap, telemetry);

        telemetry.addLine("Initialized. Waiting for start...");
        telemetry.update();

        waitForStart();

        if (opModeIsActive()) {
//            for (int i = 1; i <= 5; i++) {
//                auto.driveForward(this, 500, 0.6);
//                auto.strafe(this, 500, 0.6);
//                auto.driveForward(this,0, 0.6);
//                auto.strafe(this,  0, 0.6);
//            auto.moveTo(this,500, 800, 1,0.007);
//            auto.moveTo(this,-500, -500, 1,0.007);
//            auto.moveTo(this, 0, 0, 1,0.007);

//            for (int i = 0; i<4; i++) {
//                auto.TurnTo(this,0,0.8);.
//                auto.moveTo(this,500,0,0.8,0.035);
//                auto.moveTo(this,500,-500,0.8,0.035);
//                auto.moveTo(this,0,-500,0.8,0.035);
//                auto.moveTo(this,0,0,0.8,0.035);
//                }
            telemetry.addData("a","squaretest begin");
            auto.testCRServo(this);
            /*
            auto.TurnTo(this, 90, 1);
            auto.TurnTo(this, 45, 1);
            auto.TurnTo(this, -90, 1);
            auto.TurnTo(this,0,1);*/
        }
    }
}

