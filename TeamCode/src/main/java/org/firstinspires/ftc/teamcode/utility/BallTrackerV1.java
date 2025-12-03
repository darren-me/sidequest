//package org.firstinspires.ftc.teamcode.utility;
//
//import com.qualcomm.robotcore.hardware.HardwareMap;
//
//import org.firstinspires.ftc.robotcore.external.Telemetry;
//import org.firstinspires.ftc.teamcode.AxonServo;
//
//import java.util.ArrayList;
//
//
//// Ball tracker for continuous rotation servo (very L)
//// Ball position tracker goes: 0--> empty; 1--> purple; 2--> green
//
//public class BallTrackerV1 extends util {
//    public ArrayList<Integer> ballpos = new ArrayList<>(3);
//    public final AxonServo axonServo;
//    private static final double[] intakePositions = {0,1.1,2.2};
//    private static final double[] outtakePositions = {0.55,1.65,2.75};
//    private boolean intakeAlign = true; //which list (which alignment is sorter at)
//    private int position = 0; // index of list for current voltage value
//
//    public BallTrackerV1(HardwareMap hardwareMap, Telemetry telemetry) {
//        super(hardwareMap, telemetry);
//        axonServo = new AxonServo();
//        axonServo.rotate(selector, selectorInfo, tele, 3.25, 1);
//        for (int i=0;i<3;i++) {
//            ballpos.add(i, 0);
//    }
//    }
//// The alignment will be different, since intake/outtake cannot both have a ball at the same time.
//// The balls are tracked clockwise, with the point of alignment as first index in the ArrayList.
//// Index 0 will always be whatever the thing is aligned to.
//
//    public double[] positions(boolean intakeAlign) {
//        if (intakeAlign) {
//            return intakePositions;
//        } else {
//            return outtakePositions;
//        }
//    }
//
//    public boolean checkEmpty() {
//        for (int el : ballpos) {
//            if (el!=0) {
//                return false;
//            }
//        }
//        return true;
//    }
//
//    public void swapAlignment(boolean alignIntake) { // true if you are at intake align
//        if (alignIntake) {
//            position = (position + 1) % 3;
//            axonServo.rotate(selector,selectorInfo, tele, positions(!intakeAlign)[position],1);
//            intakeAlign = !intakeAlign;
//            int first = ballpos.remove(0);
//            ballpos.add(2, first);
//        } else {
//            axonServo.rotate(selector,selectorInfo, tele, positions(!intakeAlign)[position],1);
//            intakeAlign = !intakeAlign;
//            int first = ballpos.remove(0);
//            ballpos.add(2, first);
//        }
//    }
//
//// Turn right is clockwise turn; left is counterclockwise. Think of it looking at the turning
//// mechanism from above.
//
//    public void turnRight() { // move all values one unit to the right by placing last element in first
//        int last = ballpos.remove(2);
//        ballpos.add(0,last);
//        position = (position + 1) % 3;
//        //axonServo.rotate(selector,selectorInfo, tele,positions(intakeAlign)[position],1);
//        axonServo.rotate(selector,selectorInfo,tele,positions(intakeAlign)[position],1);
//        // sorter can rotate in proper directions
//    }
//
//    public void turnLeft() { // reverse of turnright
//        int first = ballpos.remove(0);
//        ballpos.add(2,first);
//        position = (position - 1) % 3;
//        axonServo.rotate(selector, selectorInfo, tele, positions(intakeAlign)[position],1);
//    }
//
//    public void turnToEmpty() {
//        if (ballpos.get(1) == 0) {
//            turnLeft();
//        } else if (ballpos.get(2) == 0) {
//            turnRight();
//        } else {
//            assert true;
//        }
//    }
//
//    public void turnToColor(int color) {
//        if (ballpos.get(1) == color) {
//            turnLeft();
//        } else if (ballpos.get(2) == color) {
//            turnRight();
//        } else {
//            assert true;
//        }
//    }
//
//    public void intakeElement(int element) {
//        ballpos.set(0,element); // Sets intake slot to whatever color it is
//    }
//
//    public void outtakeElement() {
//        ballpos.set(0,0); // Sets outtake slot to empty
//    }
//}
