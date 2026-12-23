package org.firstinspires.ftc.teamcode.biobuzz;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.teamcode.hardware.Blocker;
import org.firstinspires.ftc.teamcode.hardware.Flywheel;
import org.firstinspires.ftc.teamcode.hardware.Intake;
import org.firstinspires.ftc.teamcode.hardware.MecanumDrivetrain;
import org.firstinspires.ftc.teamcode.hardware.ServoGates;

@TeleOp(name="Soundwave Mecanum Code")
public class SoundwaveMecanum extends OpMode {

    MecanumDrivetrain drivetrain = new MecanumDrivetrain();
    Intake intake = new Intake();
    double forward, strafe, rotate;
    private boolean dpadWasPressed = false;
    private boolean blockerIsUp = false;

    @Override
    public void init() {
        drivetrain.init(hardwareMap);
    }

    @Override
    public void loop() {

        // Mecanum drivetrain
        // Uses absolute values > 0.1 to prevent stick drift
        if (Math.abs(gamepad1.left_stick_y) > 0.1) {
            forward = -gamepad1.left_stick_y;
        } else {
            forward = 0;
        }
        if (Math.abs(gamepad1.left_stick_x) > 0.1) {
            strafe = gamepad1.left_stick_x;
        } else {
            strafe = 0;
        }
        if (Math.abs(gamepad1.right_stick_x) > 0.1) {
            rotate = gamepad1.right_stick_x;
        } else {
            rotate = 0;
        }
        // Dpad controls for mecanum
        if (gamepad1.dpad_up) {
            forward = 1;
        }
        if (gamepad1.dpad_left) {
            strafe = -1;
        }
        if (gamepad1.dpad_right) {
            strafe = 1;
        }
        if (gamepad1.dpad_down) {
            forward = -1;
        }
        drivetrain.drive(forward, strafe, rotate); // Use .driveFieldRelative for field relative or .drive for robot relative
        if (gamepad1.touchpadWasPressed()) {
            drivetrain.resetIMU(); // Reset the IMU to ensure accurate field-relative driving
        }
    }

    // Turret

}
