#!/bin/sh

OS=$(uname)
HOST="$(hostname)"

[ $OS = "FreeBSD" ] && {
	sysctl dev.cpu.0.freq
	sysctl hw.acpi.thermal.tz0.temperature
	echo "Charge remaining: $(apm -l)%"
	echo "Estimatd run time: $(( $(apm -t) / 60)) min"
	date
}

[ $OS = "OpenBSD" ] && {
	sysctl hw | egrep '0\.temp0|cpus|setp|acpibat|acpiac|fan0';
	apm -lm 
	date
}

[ $OS = "Linux" ] && {
	sensors | grep -E 'Core|temp1|fan1' # from the lm-sensors package
	lscpu | grep "^CPU MHz:"
	if [ "${HOST}" = 'taco' ]; then
		upower -b | grep -E "energy-rate:|percentage|energy:|energy-full:|time|state:"
	else
		upower -i /org/freedesktop/UPower/devices/battery_BAT0 | grep -E 'percentage|battery$'
		upower -i /org/freedesktop/UPower/devices/line_power_AC | grep line
	fi
	date +%FT%T%Z
}
