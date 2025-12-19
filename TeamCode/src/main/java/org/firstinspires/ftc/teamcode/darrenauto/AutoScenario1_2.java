package org.firstinspires.ftc.teamcode.darrenauto;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.GoBildaPinpointDriver;
import org.firstinspires.ftc.teamcode.HardwareInit;
import org.firstinspires.ftc.teamcode.utility.RobotFunctions;
import org.firstinspires.ftc.teamcode.utility.Intake;

@Autonomous(name="Scenario 1 red", group="Auto scenarios")
public class AutoScenario1_2 extends LinearOpMode {

    GoBildaPinpointDriver odo;
    @Override
    public void runOpMode() throws InterruptedException {
        RobotFunctions auto = new RobotFunctions(hardwareMap, telemetry);
        Intake intake = new Intake(hardwareMap, telemetry);

        telemetry.addLine("Waiting for start...");
        telemetry.update();

        auto.ballTrackerV2.intakeElement(0,2);
        auto.ballTrackerV2.intakeElement(1,1);
        auto.ballTrackerV2.intakeElement(2,1);

        double kP = 0.001;
        double speed = 0.9;

        waitForStart();

        auto.motor.setPower(0.7);

        auto.servoTest.setPosition(0.08);

        intake.setFast();
        intake.startIntake(false);

        if (opModeIsActive()) {
            auto.moveTo(this,-200,-1250,speed,kP);
            auto.TurnTo(this,0,0.75);
            auto.shoot(this, new int[] {});

            for (int i = 0; i<3; i++) {
                auto.TurnTo(this,0,0.75);
                if (i!=0) {
                    auto.moveTo(this, -200, -1320 - (i * 610), speed, kP);
                }
                auto.TurnTo(this,5,0.75);
                auto.startMotors(0.35);
                this.sleep(500);
                auto.ballTrackerV2.getBalls(this,auto,3);
                auto.startMotors(-0.5);
                this.sleep(500);
                auto.TurnTo(this,0,0.75);
                if (i!=2) {
                    auto.moveTo(this, -200, -1250, speed, kP);
                    auto.TurnTo(this,0,0.75);
                    auto.shoot(this,new int[] {});
                } else {
                    assert true;
                }
            }
        }
    }
}
