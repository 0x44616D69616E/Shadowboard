# Chess and transport

Shadowboard is a two-player chess application over I2P SAM streaming. Create a match, exchange a private invitation and join using the intended peer's invitation. The invitation contains a bearer authorization token and expiration; it does not verify a person's identity. The app validates legal moves and state hashes and supports standard chess rules, configurable clocks and local game history.

Clocks are maintained locally and peer clock displays are estimates. Modified clients can cheat; the app is not a trusted anti-cheat or rating service. Interruption of the stream or Android process can end a match; session recovery is not implemented. A prepared SAM session or router-ready status is not evidence of a connected opponent.

The default shared Umbra route checks strict VPN protection and client membership. Embedded i2pd and external SAM are explicit alternatives without Umbra's guard. Raw SAM sockets are unauthenticated and no routing mode guarantees anonymity. Keep invitations, QR codes and exported game histories private. See [recommended settings](../README.md#recommended-security-settings-and-controls).
