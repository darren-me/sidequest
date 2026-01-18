package org.firstinspires.ftc.teamcode.TeleOP;
//import org.firstinspires.ftc.teamcode.PIDController.kD;

//we want to click a button to shift the angle to the specific position.
//Where are we pulling the data from?
// - List, Dict,
// List[1]?


import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.util.RobotLog;
import org.firstinspires.ftc.teamcode.utility.PIDFController;

@TeleOp(name="servoWacky", group="Test")

public class angleShifter extends LinearOpMode{

    private DcMotor motor;

    private Servo servoTest;

    private PIDFController pidfController;
    public static double kP = 0.8;
    public static double kI = 0.0; //0.0000000001;
    public static double kD = 0.0;
    private static final double target_RPM = 312.0; //expected 348
    private static final double setRPM = 251.3;
    private static final double CPR = 1538.0; //WTF DO I CHANGE THIS TO

    //[-1,0,1]
    //Pattern check, each one gets a color, find color and adjust. if in cur slot launch, if not check left and right.
    // launch ball clear.

    public void runOpMode() throws InterruptedException {

        servoTest = hardwareMap.get(Servo.class, "servoTest");
        motor = hardwareMap.get(DcMotor.class, "motorTest");
        motor.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        motor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        motor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        //PID Coefficient
        PIDFController.PIDCoefficients coefficients = new PIDFController.PIDCoefficients();
        coefficients.kP = kP;
        coefficients.kI = kI;
        coefficients.kD = kD;
        PIDFController pidfController = new PIDFController(coefficients, 0.0, 0.0, 0.0 /*getHoldPower()*/);

        telemetry.addLine("Setup");
        telemetry.update();

        waitForStart();

        double prevPos = motor.getCurrentPosition();
        double prevTime = getRuntime();


        while (opModeIsActive()) {
            //0 up 1 down
            double currPos = motor.getCurrentPosition();
            double currTime = getRuntime();

            double delPos = currPos - prevPos;
            double delTime = currTime - prevTime;


            //servo pos: 0.6 moves up
            //servo pos: 0.8

            double RevPerMin = (delPos / CPR) / delTime * 60.0;
            double prevSer = servoTest.getPosition();
            if (gamepad1.right_stick_y >= 0.5){
                servoTest.setPosition(servoTest.getPosition()-0.001);
            } else if (gamepad1.right_stick_y <= -0.5){
                servoTest.setPosition(servoTest.getPosition()+0.001);
            }
            double delta = servoTest.getPosition()-prevSer;

            //pidfController.targetVelocity = target_RPM; // target speed in RPM
            //double power = pidfController.update(System.nanoTime(), 0.0, RevPerMin); // measured speed
            //motor.setPower(power);

            /*
            int start = motor.getCurrentPosition();
            Thread.sleep(2000);
            int end = motor.getCurrentPosition();
            int delta = end - start;
            double RPM = (delta / CPR) / 2.0 * 60.0; // 2 sec
            */


            double power = (0.8);
            motor.setPower(power);


            RobotLog.d("(Eric Test)Target RPM %f", target_RPM);
            RobotLog.d("(Eric Test Current RPM %f", RevPerMin*2.8);
            //RobotLog.d("(Eric Test)Motor Power %f", power);
            RobotLog.d("(Eric Test)Time: %f", time);
            telemetry.addData("(Eric Test Current RPM %f", RevPerMin*2.8);
            telemetry.addData("Servo Pos %f:", servoTest.getPosition());
            telemetry.addData("Delta Pos %f:", delta);
            telemetry.update();
            //RobotLog.d("FINDME%f", RPM);
            //break;



            /*
            prevPos = currPos;
            prevTime = currTime;

            if (time > 10) break;

             */
        }
        motor.setPower(0);
    }
}
