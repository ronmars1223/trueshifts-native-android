const {execFileSync} = require('node:child_process');
const {setTimeout: sleep} = require('node:timers/promises');

const adb = process.argv[2];
const selected = process.env.ANDROID_SERIAL;
const run = (...args) => execFileSync(adb, args, {
  encoding: 'utf8', timeout: 5000, stdio: ['ignore', 'pipe', 'pipe'],
}).trim();

async function waitForBoot(serial) {
  const deadline = Date.now() + 180000;
  let waiting = false;
  while (Date.now() < deadline) {
    try {
      if (run('-s', serial, 'shell', 'getprop', 'sys.boot_completed') === '1' &&
          run('-s', serial, 'shell', 'pm', 'path', 'android').startsWith('package:')) {
        console.log(serial + ' is ready for installation.');
        return;
      }
    } catch {
      // ADB can briefly disconnect while Android starts its system services.
    }
    if (!waiting) console.log('Waiting for ' + serial + ' to finish booting…');
    waiting = true;
    await sleep(1500);
  }
  throw new Error(serial + ' did not finish booting in 3 minutes. Open it in Device Manager and retry once the home screen appears.');
}

async function main() {
  const devices = run('devices').split(/\r?\n/);
  const targets = devices.filter(line => /^emulator-\d+\s+device\b/.test(line))
    .map(line => line.split(/\s+/)[0])
    .filter(serial => !selected || selected === serial);
  await Promise.all(targets.map(waitForBoot));
}

main().catch(error => {
  console.error(error.message);
  process.exitCode = 1;
});
