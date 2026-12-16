# Shadowboard v0.3.16

- Embedded router startup stages and clearer connection guidance.
- Match foreground transport service with Disconnect notification and configurable background operation.
- Embedded router stays active when the activity finishes; explicitly disconnect to shut it down.
- Active matches remain activity-owned and cannot survive activity destruction or process termination.
