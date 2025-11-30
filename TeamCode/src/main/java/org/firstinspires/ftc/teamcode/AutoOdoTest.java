package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.robot.Robot;

import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;

@Autonomous(name="SquareTest", group="Test")
public class AutoOdoTest extends LinearOpMode {

    @Override
    public void runOpMode() throws InterruptedException {

        telemetry.addLine("Initialized. Waiting for start...");
        telemetry.update();

        RobotFunctions auto = new RobotFunctions(hardwareMap,telemetry);
        waitForStart();

        if (opModeIsActive()) {
            auto.TurnTo(this,0,0.7);
        }
    }
}

