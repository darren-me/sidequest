package org.firstinspires.ftc.teamcode.utility;

import com.qualcomm.robotcore.hardware.AnalogInput;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.CRServo;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.HardwareInit;

import java.util.ArrayList;

// Ball position tracker goes: 0--> empty; 1--> purple; 2--> green

public class BallTracker extends util {
    public static ArrayList<Integer> ballpos = new ArrayList<>();
    public static String alignment = "intake";

    public BallTracker(HardwareMap hardwareMap, Telemetry telemetry) {
        super(hardwareMap, telemetry);
    }
// The alignment will be different, since intake/outtake cannot both have a ball at the same time.
// The balls are tracked clockwise, with the point of alignment as first index in the ArrayList.

    public void setAlignment(String align) {
        if ((align.equals("intake") || align.equals("outtake"))) {
            if (align.equals(BallTracker.alignment)) {
                alignment = alignment;
                servoRotate(selector, selectorInfo, 60, 0.7);
                int first = ballpos.remove(0);
                ballpos.add(2, first);
            } else {
                assert true;
            }
        } else {
            tele.addData("Bad Direction:","impossible alignment");
            tele.update();
        }

    }

    public void swapAlignment() {
        if (alignment.equals("intake")) {
            setAlignment("outtake");
        } else {
            setAlignment("intake");
        }
    }

// Turn right is clockwise turn; left is counterclockwise. Think of it looking at the turning
// mechanism from above.

    public void turnRight() { // move all values one unit to the right by placing last element in first
        int last = ballpos.remove(2);
        ballpos.add(0,last);
        servoRotate(selector, selectorInfo, 120,0.7);
        // sorter can rotate in proper directions
    }

    public void turnLeft() { // reverse of turnright
        int first = ballpos.remove(0);
        ballpos.add(2,first);
        servoRotate(selector, selectorInfo, -120,0.7);
    }

    public void turnToEmpty() {
        if (ballpos.get(1) == 0) {
            turnLeft();
        } else if (ballpos.get(2) == 0) {
            turnRight();
        } else {
            assert true;
        }
    }

    public void servoRotate(CRServo servo, AnalogInput ai, double angle, double speed) {
        servo.setPower(Math.signum(angle)*speed);

    }
}
