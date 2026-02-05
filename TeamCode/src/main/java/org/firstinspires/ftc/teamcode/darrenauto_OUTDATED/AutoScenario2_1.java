package org.firstinspires.ftc.teamcode.darrenauto_OUTDATED;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;

import org.firstinspires.ftc.teamcode.utility.Intake;
import org.firstinspires.ftc.teamcode.utility.RobotFunctions;

//@Autonomous(name="Scenario 2 blue", group="Auto scenarios")
public class AutoScenario2_1 extends LinearOpMode{

    @Override
    public void runOpMode() throws InterruptedException {
        RobotFunctions auto = new RobotFunctions(hardwareMap, telemetry);
        Intake intake = new Intake(hardwareMap,telemetry);

        telemetry.addLine("Waiting for start...");
        telemetry.update();

        auto.ballTrackerV2.intakeElement(0,2);
        auto.ballTrackerV2.intakeElement(1,1);
        auto.ballTrackerV2.intakeElement(2,1);

        double kP = 0.0011;
        double speed = 0.7;

        waitForStart();

        auto.servoTest.setPosition(0.04);
        auto.motor.setPower(0.98);

        intake.setFast();
        intake.startIntake(false);

        if (opModeIsActive()) {
            telemetry.clear();
            auto.moveTo(this,-100,-450,speed,kP);
            auto.TurnTo(this,0,0.75);
            auto.shootFar(this,1000);
            auto.moveTo(this,100,-180,speed,kP);
            for (int i = 0; i < 3; i++) {
                auto.TurnTo(this,10,0.7);
                auto.startMotors(0.3);
                this.sleep(1000);
                auto.ballTrackerV2.getBalls(this,auto,3);
                if (i!=1) {
                    auto.moveTo(this,-100,-450,speed,kP);
                    auto.TurnTo(this,0,0.75);
                    auto.shootFar(this, 1000);
                    auto.moveTo(this, 100, -180, speed, kP);
                } else {
                    auto.moveTo(this,200,-800,speed,kP);
                    break;
                }
            }
        }
    }
}
