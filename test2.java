package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;

@TeleOp(name = "BIOBUZZ TeleOp", group = "Main")
public class test2 extends LinearOpMode {


    DcMotor frontLeft;
    DcMotor frontRight;
    DcMotor backLeft;
    DcMotor backRight;

    DcMotor intake;
    DcMotor launcher;

    @Override
    public void runOpMode() {

        frontLeft = hardwareMap.get(DcMotor.class, "frontLeft");//sa schimb trag in stefan
        frontRight = hardwareMap.get(DcMotor.class, "frontRight");
        backLeft = hardwareMap.get(DcMotor.class, "backLeft");
        backRight = hardwareMap.get(DcMotor.class, "backRight");

        intake = hardwareMap.get(DcMotor.class, "intake");
//        launcher = hardwareMap.get(DcMotor.class, "launcher");

        frontLeft.setDirection(DcMotor.Direction.REVERSE);
        backLeft.setDirection(DcMotor.Direction.REVERSE);

        telemetry.addLine("BIOBUZZ ready");
        telemetry.update();

        waitForStart();

        while (opModeIsActive()) {


            double y = -gamepad1.left_stick_y;
            double x = gamepad1.left_stick_x;
            double rx = gamepad1.right_stick_x;

            double frontLeftPower  = y + x + rx;
            double backLeftPower   = y - x + rx;
            double frontRightPower = y - x - rx;
            double backRightPower  = y + x - rx;

            double max = Math.max(
                    1.0,
                    Math.max(
                            Math.abs(frontLeftPower),
                            Math.max(
                                    Math.abs(backLeftPower),
                                    Math.max(
                                            Math.abs(frontRightPower),
                                            Math.abs(backRightPower)
                                    )
                            )
                    )
            );

            frontLeftPower /= max;
            backLeftPower /= max;
            frontRightPower /= max;
            backRightPower /= max;

            frontLeft.setPower(frontLeftPower);
            backLeft.setPower(backLeftPower);
            frontRight.setPower(frontRightPower);
            backRight.setPower(backRightPower);
            if (gamepad1.right_bumper) {
                intake.setPower(1.0);
            }
            else if (gamepad1.left_bumper) {
                intake.setPower(-1.0);
            }
            else {
                intake.setPower(0);
            }
  //          double launcherPower = gamepad1.right_trigger;

    //        launcher.setPower(launcherPower);

            telemetry.addData("Intake", intake.getPower());
      //      telemetry.addData("Launcher", launcher.getPower());

            telemetry.update();
        }
    }
}

package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.hardware.DcMotor;

@Autonomous(name = "BIOBUZZ Pseudo Auto", group = "Autonomous")
public class BioBuzzPseudoAuto extends LinearOpMode {

    DcMotor frontLeft, frontRight, backLeft, backRight;
    DcMotor intake, launcher;

    @Override
    public void runOpMode() {

        frontLeft = hardwareMap.get(DcMotor.class, "frontLeft");
        frontRight = hardwareMap.get(DcMotor.class, "frontRight");
        backLeft = hardwareMap.get(DcMotor.class, "backLeft");
        backRight = hardwareMap.get(DcMotor.class, "backRight");

        intake = hardwareMap.get(DcMotor.class, "intake");
        launcher = hardwareMap.get(DcMotor.class, "launcher");

        frontLeft.setDirection(DcMotor.Direction.REVERSE);
        backLeft.setDirection(DcMotor.Direction.REVERSE);

        stopRobot();

        telemetry.addLine("BIOBUZZ PSEUDO AUTO READY");
        telemetry.update();

        waitForStart();

        if (isStopRequested()) return;

        try {
            shoot();

            waitSeconds(20);

            moveBackward(0.4, 2000);

        } finally {
            stopRobot();
        }
    }

    private void shoot() {
        if (!opModeIsActive()) return;

        intake.setPower(1.0);
        launcher.setPower(1.0);

        sleep(3000);

        intake.setPower(0);
        launcher.setPower(0);
    }

    private void waitSeconds(double seconds) {
        sleep((long) (seconds * 1000));
    }

    private void moveBackward(double power, long duration) {
        move(-power, 0, 0, duration);
    }

    private void moveForward(double power, long duration) {
        move(power, 0, 0, duration);
    }

    private void move(double y, double x, double rx, long duration) {

        if (!opModeIsActive()) return;

        double fl = y + x + rx;
        double bl = y - x + rx;
        double fr = y - x - rx;
        double br = y + x - rx;

        double max = Math.max(1.0,
                Math.max(Math.abs(fl),
                Math.max(Math.abs(bl),
                Math.max(Math.abs(fr), Math.abs(br)))));

        frontLeft.setPower(fl / max);
        backLeft.setPower(bl / max);
        frontRight.setPower(fr / max);
        backRight.setPower(br / max);

        sleep(duration);

        stopDrive();
    }

    private void stopDrive() {
        frontLeft.setPower(0);
        frontRight.setPower(0);
        backLeft.setPower(0);
        backRight.setPower(0);
    }

    private void stopRobot() {
        if (frontLeft != null) frontLeft.setPower(0);
        if (frontRight != null) frontRight.setPower(0);
        if (backLeft != null) backLeft.setPower(0);
        if (backRight != null) backRight.setPower(0);

        if (intake != null) intake.setPower(0);
        if (launcher != null) launcher.setPower(0);
    }
}
