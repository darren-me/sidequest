package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.AnalogInput;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotorSimple;

import org.firstinspires.ftc.robotcore.external.Telemetry;

@Autonomous(name="ServoTest",group="Test")
public class servotestprogram extends LinearOpMode {
    private CRServo servo;
    private AnalogInput servoInfo;

    @Override
    public void runOpMode() throws InterruptedException {
        servo = hardwareMap.get(CRServo.class, "selector");
        servo.setDirection(DcMotorSimple.Direction.FORWARD);

        servoInfo = hardwareMap.get(AnalogInput.class,"selectorInfo");

        telemetry.addLine("Initialized. Waiting for start...");
        telemetry.addLine(servoInfo.getConnectionInfo());
        telemetry.addLine(servoInfo.getDeviceName());
        telemetry.update();

        waitForStart();

        if (opModeIsActive()) {
            servo.setPower(0.5);
            while (opModeIsActive()) {
                double voltage = servoInfo.getVoltage();
                telemetry.addData("voltage:",voltage);
                telemetry.update();
                if (voltage<1.5 && voltage>1) {
                    servo.setPower(0);
                }
            }
        }
    }
}
