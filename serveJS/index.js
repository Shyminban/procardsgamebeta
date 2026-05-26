const net = require('net');

let waiting = null;
let players = {};
let battles = {};

const server = net.createServer((socket) => {
    const id = Math.random().toString(36).substring(7);
    players[id] = { socket: socket, hero: 0, action: null, lastActionTime: null };
    console.log(`[SERVER] Player ${id} connected`);

    socket.on('data', (data) => {
        const messages = data.toString().trim().split('\n');

        messages.forEach(msg => {
            if (!msg) return;

            console.log(`[SERVER] [${id}] Received: "${msg}"`);

            if (msg === 'FIND_MATCH') {
                if (waiting === null) {
                    waiting = id;
                    console.log(`[SERVER] [${id}] Added to waiting queue`);
                } else if (waiting !== id) {
                    const player1 = waiting;
                    const player2 = id;
                    battles[player1] = player2;
                    battles[player2] = player1;

                    console.log(`[SERVER] MATCH created: ${player1} vs ${player2}`);

                    players[player1].socket.write(`MATCH:${player2}:${players[player2].hero}\n`);
                    players[player2].socket.write(`MATCH:${player1}:${players[player1].hero}\n`);
                    waiting = null;
                }
            }

            if (msg.startsWith('SET_HERO:')) {
                const hero = parseInt(msg.split(':')[1]);
                if (!isNaN(hero)) {
                    players[id].hero = hero;
                    console.log(`[SERVER] [${id}] Set hero to ${hero}`);
                }
            }

            if (msg.startsWith('ACTION:')) {
                const action = msg.split(':')[1];
                const opponent = battles[id];

                if (opponent && players[opponent]) {
                    console.log(`[SERVER] [${id}] Action: ${action}, Opponent action: ${players[opponent].action}`);

                    players[id].action = action;
                    players[id].lastActionTime = Date.now();

                    if (players[opponent].action !== null) {
                        const action1 = players[id].action;
                        const action2 = players[opponent].action;

                        console.log(`[SERVER] Both have actions! Sending results`);

                        players[id].socket.write(`RESULT:${action2}:${action1}\n`);
                        players[opponent].socket.write(`RESULT:${action1}:${action2}\n`);

                        players[id].action = null;
                        players[opponent].action = null;
                    } else {
                        console.log(`[SERVER] [${id}] Waiting for opponent action`);
                        players[id].socket.write('WAIT_OPPONENT\n');
                    }
                } else {
                    console.log(`[SERVER] [${id}] No opponent found!`);
                }
            }

            if (msg === 'CANCEL' && waiting === id) {
                waiting = null;
                console.log(`[SERVER] [${id}] Cancelled search`);
            }

            if (msg === 'GAME_END') {
                const opponent = battles[id];
                if (opponent && players[opponent]) {
                    players[opponent].socket.write('OPPONENT_DISCONNECTED\n');
                }
                if (battles[opponent]) {
                    delete battles[opponent];
                }
                delete battles[id];
                players[id].action = null;
                if (players[opponent]) {
                    players[opponent].action = null;
                }
                console.log(`[SERVER] Game ended for ${id}`);
            }
        });
    });

    socket.on('close', () => {
        console.log(`[SERVER] Player ${id} disconnected`);

        if (waiting === id) waiting = null;

        const opponent = battles[id];
        if (opponent && players[opponent]) {
            players[opponent].socket.write('OPPONENT_DISCONNECTED\n');
            players[opponent].action = null;
            delete battles[opponent];
        }

        delete players[id];
        delete battles[id];
    });

    socket.on('error', (err) => {
        console.log(`[SERVER] Error for ${id}: ${err.message}`);
    });
});

server.listen(8080, () => {
    console.log('[SERVER] Ready on port 8080');
});