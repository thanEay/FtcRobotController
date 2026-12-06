package org.firstinspires.ftc.teamcode.biobuzz;

import com.qualcomm.robotcore.eventloop.opmode.Disabled;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;

@TeleOp
//@Disabled
public class KutalpWantsServosToWork extends OpMode {

    private Servo leftBlockerServoByIntakeMotor;
    private Servo rightBlockerServo;

    private double leftDownPosition = 0.1;
    private double leftUpPosition = 0.5;
    private double rightDownPosition = 0.9;
    private double rightUpPosition = 0.5;

    public void init() {
        rightBlockerServo = hardwareMap.get(Servo.class, "rightBlockerServo");
        leftBlockerServoByIntakeMotor = hardwareMap.get(Servo.class, "leftBlockerServo");
    }

    public void loop() {
        if (gamepad1.cross) {
            rightBlockerServo.setPosition(0);
            telemetry.addLine("Cross is pressed");
        }
        else if (gamepad1.circle) {
            rightBlockerServo.setPosition(1);
            telemetry.addLine("Circle is pressed");
        }
        else {
            rightBlockerServo.setPosition(0.5);
        }
        if (gamepad2.cross) {
            leftBlockerServoByIntakeMotor.setPosition(0);
            telemetry.addLine("Cross is pressed");
        }
        else if (gamepad2.circle) {
            leftBlockerServoByIntakeMotor.setPosition(1);
            telemetry.addLine("Circle is pressed");
        }
        else {
            leftBlockerServoByIntakeMotor.setPosition(0.5);
        }


    }
}
