package org.firstinspires.ftc.teamcode.utility;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;

import org.firstinspires.ftc.teamcode.GoBildaPinpointDriver;

@Autonomous(name="shootingTest",group="testing")
public class shooting extends LinearOpMode {
    private RobotFunctions auto;
    private Intake intake;

    GoBildaPinpointDriver odo;
    @Override
    public void runOpMode() throws InterruptedException {
        auto = new RobotFunctions(hardwareMap, telemetry);
        intake = new Intake(hardwareMap, telemetry);

        telemetry.addLine("Waiting for start...");
        telemetry.update();

        intake.startIntake(false);

        auto.ballTrackerV2.intakeElement(0,2);
        auto.ballTrackerV2.intakeElement(1,1);
        auto.ballTrackerV2.intakeElement(2,1);

        waitForStart();

        while (opModeIsActive()) {
            auto.servoTest.setPosition(0);
        }
    }
}
