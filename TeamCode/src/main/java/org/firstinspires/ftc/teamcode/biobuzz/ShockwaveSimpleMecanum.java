package org.firstinspires.ftc.teamcode.biobuzz;

import com.qualcomm.robotcore.eventloop.opmode.Disabled;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.hardware.Flywheel;
import org.firstinspires.ftc.teamcode.hardware.Intake;
import org.firstinspires.ftc.teamcode.hardware.ServoGates;
import org.firstinspires.ftc.teamcode.hardware.SimpleMecanumDrivetrain;

//Uses config file Simple Mecanum Full
@TeleOp
@Disabled
public class ShockwaveSimpleMecanum extends OpMode {

    Flywheel flywheel = new Flywheel();
    SimpleMecanumDrivetrain drivetrain = new SimpleMecanumDrivetrain();
    Intake intake = new Intake();
    ServoGates servoGates = new ServoGates();
    private static final double intakeMaxPower = 1.0;
    private static final double flywheelMaxPower = 0.5;
    private boolean continuousIntake = false;


    @Override
    public void init() {
        flywheel.init(hardwareMap);
        drivetrain.init(hardwareMap);
        intake.init(hardwareMap);
        servoGates.init(hardwareMap);
    }

    @Override
    public void loop() {
        // Drivetrain
        if (gamepad1.dpad_left) {
            drivetrain.moveLeft();
        }
        else if (gamepad1.dpad_right) {
            drivetrain.moveRight();
        }
        else if (gamepad1.dpad_up) {
            drivetrain.moveForward();
        }
        else if (gamepad1.dpad_down) {
            drivetrain.moveBackward();
        }
        else if (gamepad1.right_stick_x > 0) {
            drivetrain.turnLeftWithPower(gamepad1.right_stick_x);
        }
        else if (gamepad1.right_stick_x < 0) {
            drivetrain.turnRightWithPower(-gamepad1.right_stick_x);
        }
        else {
            drivetrain.stop();
        }

        // Intake
        if (gamepad1.right_trigger_pressed) {
            intake.setIntakeMotor(intakeMaxPower); // Set intake power
            continuousIntake = true;
        }
        else if (gamepad1.right_bumper) {
            intake.setIntakeMotor(-0.7 * intakeMaxPower); // Allow intake to push ball back out
            continuousIntake = false;
        }
        else {
            /* Uncomment for the intake to be continuously on
            if (continuousIntake) {
                intake.setIntakeMotor(0.5);
            }
            else {
                intake.setIntakeMotor(0);
            }
            */
            intake.setIntakeMotor(0);
        }
        if (gamepad1.touchpadWasPressed()) { // Code for disabling continuousIntake, currently practically unused
            continuousIntake = false;
        }

        // Flywheel
        if (gamepad1.left_trigger_pressed) {
            flywheel.setFlywheelSpeed(flywheelMaxPower); // Set flywheel speed
        }
        else {
            flywheel.stopFlywheel();
        }

        // Servo Gates
        if (gamepad1.cross) {
            servoGates.openPollenServo();
        }
        else {
            servoGates.closePollenServo();
        }

        if (gamepad1.circle) {
            servoGates.openNectarServo();
        }
        else {
            servoGates.closeNectarServo();
        }
    }

}
