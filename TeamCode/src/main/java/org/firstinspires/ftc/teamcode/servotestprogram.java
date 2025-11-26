package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.AnalogInput;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.utility.BallTracker;
import org.firstinspires.ftc.teamcode.AxonServo;

@Autonomous(name="ServoTest",group="Test")
public class servotestprogram extends LinearOpMode {
    public AxonServo axonServo;

    @Override
    public void runOpMode() throws InterruptedException {
        BallTracker ballTracker = new BallTracker(hardwareMap, telemetry);

        CRServo servo = hardwareMap.get(CRServo.class, "selector");
        servo.setDirection(DcMotorSimple.Direction.FORWARD);

        axonServo = new AxonServo();

        AnalogInput servoInfo = hardwareMap.get(AnalogInput.class, "selectorInfo");

        telemetry.addLine("Initialized. Waiting for start...");
        telemetry.addLine(servoInfo.getConnectionInfo());
        telemetry.addLine(servoInfo.getDeviceName());
        telemetry.update();

        waitForStart();

        if (opModeIsActive()) {
            axonServo.initServoAnalog(servo, servoInfo);
            axonServo.servoRotate(servo, servoInfo,300,0.7);
            axonServo.servoRotate(servo, servoInfo, -300,0.7);
            axonServo.servoRotate(servo,servoInfo,660,0.5);
//            servo.setPower(0.5);
//            while (opModeIsActive()) {
//                double voltage = servoInfo.getVoltage();
//                telemetry.addData("voltage:",voltage);
//                telemetry.update();
//                if (voltage<1.5 && voltage>1) {
//                    servo.setPower(0);
//                }
//            }
        }
    }
}
