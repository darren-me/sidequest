//package org.firstinspires.ftc.teamcode;
//
//import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
//import com.qualcomm.robotcore.hardware.DcMotor;
//import com.qualcomm.robotcore.hardware.DcMotorSimple;
//
//@Autonomous(name="SquareTest", group="Test")
//public class AutoOdoTest extends LinearOpMode {
//
//    @Override
//    public void runOpMode() throws InterruptedException {
//
//        telemetry.addLine("Initialized. Waiting for start...");
//        telemetry.update();
//
//        DcMotor fl = hardwareMap.get(DcMotor.class, "fl");
//        DcMotor fr = hardwareMap.get(DcMotor.class, "fr");
//        DcMotor bl = hardwareMap.get(DcMotor.class, "bl");
//        DcMotor br = hardwareMap.get(DcMotor.class, "br");
//
//        fl.setDirection(DcMotor.Direction.REVERSE);
//        bl.setDirection(DcMotor.Direction.FORWARD);
//        fr.setDirection(DcMotor.Direction.REVERSE);
//        br.setDirection(DcMotor.Direction.FORWARD);
//
//        fl.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
//        fr.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
//        bl.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
//        br.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
//
//        waitForStart();
//
//        if (opModeIsActive()) {
//            fl.setPower(0.5);
//            fr.setPower(0.2);
//            bl.setPower(0.2);
//            br.setPower(0.2);
//            try {
//                Thread.sleep(20000);
//            } catch (InterruptedException e) {
//                Thread.currentThread().interrupt();
//            }
//            fl.setPower(0);
//            fr.setPower(0);
//            bl.setPower(0);
//            br.setPower(0);
//        }
//    }
//}
//
