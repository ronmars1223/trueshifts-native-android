import { execFileSync, spawn } from 'node:child_process';
import { existsSync, readFileSync } from 'node:fs';
import { homedir } from 'node:os';
import { join } from 'node:path';
import { createInterface } from 'node:readline/promises';
import { setTimeout as wait } from 'node:timers/promises';

const local = existsSync('local.properties')
  ? readFileSync('local.properties', 'utf8').match(/^sdk\.dir=(.+)$/m)?.[1].trim() : null;
const sdk = local || process.env.ANDROID_HOME || process.env.ANDROID_SDK_ROOT
  || join(homedir(), 'Library', 'Android', 'sdk');
const adb = join(sdk, 'platform-tools', 'adb');
const emulator = join(sdk, 'emulator', 'emulator');
const usage = 'npm run android -- --list-devices  |  npm run android -- --device Pixel_7_Pro';

function output(command, ...args) {
  return execFileSync(command, args, { encoding: 'utf8', timeout: 15000 }).trim();
}

function devices() {
  const available = [];
  for (const line of output(adb, 'devices', '-l').split(/\r?\n/).slice(1)) {
    const [serial, state] = line.trim().split(/\s+/);
    if (!serial || state !== 'device') continue;
    let name = line.match(/model:(\S+)/)?.[1] || serial;
    if (serial.startsWith('emulator-')) {
      try {
        const avd = output(adb, '-s', serial, 'emu', 'avd', 'name').split(/\r?\n/)[0];
        if (avd && avd !== 'OK') name = avd;
      }
      catch { /* An emulator can still be connecting during startup. */ }
    }
    available.push({ name, serial });
  }
  return available;
}

async function select(args) {
  const running = devices();
  const saved = existsSync(emulator) ? output(emulator, '-list-avds').split(/\r?\n/).filter(Boolean) : [];
  const choices = [...running, ...saved.filter(name => !running.some(d => d.name === name)).map(name => ({ name }))];
  if (!choices.length) throw Error('No targets found. Create an emulator in Android Studio or authorize a USB device.');
  if (args[0] === '--device' && args.length === 2) {
    const matches = choices.filter(d => d.serial === args[1] || d.name === args[1]);
    if (matches.length !== 1) throw Error('Choose a unique device name or serial with --list-devices.');
    return matches[0];
  }
  if (args.length && (args.length !== 1 || args[0] !== '--list-devices')) throw Error(usage);
  if (!args.length && running.length === 1 && running[0].serial.startsWith('emulator-')) return running[0];
  console.log('\nAndroid devices');
  choices.forEach(({ name, serial }, i) => console.log(`  ${i + 1}. ${name}  (${serial || 'start emulator'})`));
  if (!process.stdin.isTTY) return;
  const rl = createInterface({ input: process.stdin, output: process.stdout });
  try {
    const value = (await rl.question('Choose a number, or press Enter to cancel: ')).trim();
    if (!value) return;
    if (!/^\d+$/.test(value) || !choices[Number(value) - 1]) throw Error('Invalid selection.');
    return choices[Number(value) - 1];
  } finally { rl.close(); }
}

async function start(name) {
  console.log(`Starting ${name}…`);
  const child = spawn(emulator, ['-avd', name], { detached: true, stdio: 'ignore' });
  let failure;
  child.on('error', error => { failure = error; });
  child.unref();
  const deadline = Date.now() + 180000;
  while (Date.now() < deadline) {
    if (failure) throw failure;
    const target = devices().find(d => d.serial.startsWith('emulator-') && d.name === name);
    if (target) return target.serial;
    if (child.exitCode) throw Error('Emulator failed to start. Check Android Studio Device Manager.');
    await wait(1500);
  }
  throw Error(`Timed out waiting for ${name}.`);
}

async function run() {
  const args = process.argv.slice(2);
  if (args[0] === '--help') return console.log(usage);
  if (!existsSync(adb)) throw Error('Set ANDROID_HOME to your Android SDK or configure sdk.dir in local.properties.');
  const target = await select(args);
  if (!target) return;
  const serial = target.serial || await start(target.name);
  const device = (...args) => output(adb, '-s', serial, ...args);
  console.log(`Building True Shifts for ${target.name} (${serial})…`);
  execFileSync('./gradlew', [':app:assembleDebug', '--console=plain', '--quiet'], {
    stdio: 'inherit', env: { ...process.env, ANDROID_HOME: sdk }
  });
  const deadline = Date.now() + 180000;
  while (device('shell', 'getprop', 'sys.boot_completed') !== '1') {
    if (Date.now() >= deadline) throw Error('Android did not finish booting.');
    await wait(1500);
  }
  const apk = 'app/build/outputs/apk/debug';
  const { applicationId, elements } = JSON.parse(readFileSync(join(apk, 'output-metadata.json'), 'utf8'));
  const installed = execFileSync(adb, ['-s', serial, 'install', '-r', join(apk, elements[0].outputFile)], { encoding: 'utf8' });
  if (!installed.includes('Success')) throw Error(installed);
  const launch = device('shell', 'am', 'start', '-W', '-n', applicationId + '/.MainActivity');
  if (!launch.includes('Status: ok')) throw Error(launch);
  console.log(`True Shifts is running on ${target.name}.`);
}

run().catch(error => {
  console.error(error.message);
  process.exitCode = 1;
});
