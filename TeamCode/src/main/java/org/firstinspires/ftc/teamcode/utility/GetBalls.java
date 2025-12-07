/** Absolutely unnecessary thing
 * Attempt to thread for getballs, but not needed
 * If you want go try figuring out threads lol
 */
//package org.firstinspires.ftc.teamcode.utility;
//
//import android.graphics.drawable.ColorDrawable;
//
//import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
//import com.qualcomm.robotcore.hardware.HardwareMap;
//
//import org.firstinspires.ftc.robotcore.external.Telemetry;
//
//public class GetBalls extends Thread {
//    public final Intake intake;
//    public GetBalls(HardwareMap hardwareMap, Telemetry telemetry) {
//        intake = new Intake(hardwareMap,telemetry);
//    }
//
//    public void getBalls(LinearOpMode opMode, BallColorDetection color, BallTrackerV2 b, int number) {
//        int collected = 0;
//        boolean found = false;
//        intake.setFast();
//        intake.startIntake(false);
//        while (collected < number && opMode.opModeIsActive()) {
//            int col = color.getColor(2);
//            if (col != 0) {
//                //intakeElement(col);
//                if (!found) {
//                    b.turnToNextIntake();
//                    collected++;
//                    found = true;
//                }
//            }
//            if (col == 0 && found) {
//                found = false;
//            }
//        }
//    }
//    @Override
//    public void run() {
//
//    }
//}
