package org.firstinspires.ftc.teamcode.darrenauto;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;

import org.firstinspires.ftc.teamcode.GoBildaPinpointDriver;
import org.firstinspires.ftc.teamcode.HardwareInit;
import org.firstinspires.ftc.teamcode.RobotFunctions;
import org.firstinspires.ftc.teamcode.utility.Intake;

@Autonomous(name="Scenario 1 blue", group="Auto scenarios")
public class AutoScenario1_1 extends LinearOpMode {

    GoBildaPinpointDriver odo;
    @Override
    public void runOpMode() throws InterruptedException {
        RobotFunctions auto = new RobotFunctions(hardwareMap, telemetry);
        Intake intake = new Intake(hardwareMap, telemetry);
        HardwareInit hardware = new HardwareInit(hardwareMap, telemetry);

        telemetry.addLine("Waiting for start...");
        telemetry.update();

        waitForStart();

        if (opModeIsActive()) {
            //shoot
            for (int i = 0; i<3; i++) {
                auto.moveTo(this, 0, 1320+(i*610), 0.7, 0.004);
                //collect function begin
                auto.moveTo(this, 1000, 1320+(i*610), 0.7, 0.004);
                //collect function end
                auto.moveTo(this, 0, 1320, 0.7, 0.004);
                //shoot
                auto.TurnTo(this,90,0.6);
            }
        }
    }
}
