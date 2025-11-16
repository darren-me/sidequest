/*
/*
Copyright (c) 2024 Limelight Vision

All rights reserved.

Redistribution and use in source and binary forms, with or without modification,
are permitted (subject to the limitations in the disclaimer below) provided that
the following conditions are met:

Redistributions of source code must retain the above copyright notice, this list
of conditions and the following disclaimer.

Redistributions in binary form must reproduce the above copyright notice, this
list of conditions and the following disclaimer in the documentation and/or
other materials provided with the distribution.

Neither the name of FIRST nor the names of its contributors may be used to
endorse or promote products derived from this software without specific prior
written permission.

NO EXPRESS OR IMPLIED LICENSES TO ANY PARTY'S PATENT RIGHTS ARE GRANTED BY THIS
LICENSE. THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS
"AS IS" AND ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO,
THE IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE
ARE DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT OWNER OR CONTRIBUTORS BE LIABLE
FOR ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR CONSEQUENTIAL
DAMAGES (INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR
SERVICES; LOSS OF USE, DATA, OR PROFITS; OR BUSINESS INTERRUPTION) HOWEVER
CAUSED AND ON ANY THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY, OR
TORT (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE OF
THIS SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
*/
package org.firstinspires.ftc.teamcode;
import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.LLResultTypes;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.util.RobotLog;

import org.firstinspires.ftc.robotcore.external.navigation.Pose3D;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;


/*
 * This OpMode illustrates how to use the Limelight3A Vision Sensor.
 *
 * @see <a href="https://limelightvision.io/">Limelight</a>
 *
 * Notes on configuration:
 *
 *   The device presents itself, when plugged into a USB port on a Control Hub as an ethernet
 *   interface.  A DHCP server running on the Limelight automatically assigns the Control Hub an
 *   ip address for the new ethernet interface.
 *
 *   Since the Limelight is plugged into a USB port, it will be listed on the top level configuration
 *   activity along with the Control Hub Portal and other USB devices such as webcams.  Typically
 *   serial numbers are displayed below the device's names.  In the case of the Limelight device, the
 *   Control Hub's assigned ip address for that ethernet interface is used as the "serial number".
 *
 *   Tapping the Limelight's name, transitions to a new screen where the user can rename the Limelight
 *   and specify the Limelight's ip address.  Users should take care not to confuse the ip address of
 *   the Limelight itself, which can be configured through the Limelight settings page via a web browser,
 *   and the ip address the Limelight device assigned the Control Hub and which is displayed in small text
 *   below the name of the Limelight on the top level configuration screen.
*/

@TeleOp(name = "Limelight3A", group = "Sensor")
public class SensorLimelight3A extends LinearOpMode {

    private Limelight3A limelight;
    private LimeLight limeLight;
    private final double TIME_WINDOW = 1.0; // seconds
    private final List<LLData> window = new ArrayList<>();
    private static class LLData {
        public double x;
        public double y;
        public double distance;
        public double timestamp; // seconds since program start

        public LLData(double x, double y, double distance, double timestamp) {
            this.x = x;
            this.y = y;
            this.distance = distance;
            this.timestamp = timestamp;
        }
    }

    @Override
    public void runOpMode() {

        limelight = hardwareMap.get(Limelight3A.class, "limelight");
        limeLight = new LimeLight(hardwareMap);

        limelight.pipelineSwitch(0);
        limelight.start();

        telemetry.addData(">", "Robot Ready. Press Play.");
        telemetry.update();
        waitForStart();

        double startTime = getRuntime();

        while (opModeIsActive()) {
            double currentTime = getRuntime() - startTime;

            LLResult result = limelight.getLatestResult();

            if (result != null && result.isValid()) {
                List<LLResultTypes.FiducialResult> fiducials = result.getFiducialResults();

                /*
                When downloading the robot log data into a .txt file, you should search for fiducials
                and then the terms with x (angle), y (angle), and distance (in inches) should appear

                 */
                for (LLResultTypes.FiducialResult fr : fiducials) {
                    double x = fr.getTargetXDegrees();
                    double y = fr.getTargetYDegrees();
                    double distance = limeLight.getDistance(y);

                    window.add(new LLData(x, y, distance, currentTime));

                    Iterator<LLData> iter = window.iterator();
                    while (iter.hasNext()) {
                        LLData d = iter.next();
                        if (currentTime - d.timestamp > TIME_WINDOW) {
                            iter.remove();
                        }
                    }

                    double sumX = 0, sumY = 0, sumDist = 0;
                    for (LLData d : window) {
                        sumX += d.x;
                        sumY += d.y;
                        sumDist += d.distance;
                    }
                    int n = window.size();
                    double avgX = (n > 0) ? sumX / n : Double.NaN;
                    double avgY = (n > 0) ? sumY / n : Double.NaN;
                    double avgDistance = (n > 0) ? sumDist / n : Double.NaN;

                    RobotLog.d("Limelight Data: , Time %.2f, xValue %.2f, yValue %.2f, distance %.2f", currentTime, avgX, avgY, avgDistance);

                    telemetry.addData("tx", x);
                    telemetry.addData("ty", y);
                    telemetry.addData("Average X: ", avgX);
                    telemetry.addData("Average Y: ", avgY);
                    telemetry.addData("Distance", avgDistance);
                }
            } else {
                telemetry.addData("Limelight", "No valid data");
                RobotLog.d("Limelight,Time%.2f,NaN,NaN,NaN", currentTime);
            }
            telemetry.update();
        }
        limelight.stop();
    }
}
