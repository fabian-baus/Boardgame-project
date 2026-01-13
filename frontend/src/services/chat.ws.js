import { Client } from "@stomp/stompjs";
import SockJS from "sockjs-client";
import tokenService from "./token.service";

export function createStompClient() {
  const token = tokenService.getLocalAccessToken();
  
  const client = new Client({
    webSocketFactory: () => new SockJS("/ws"),
    reconnectDelay: 3000,
    debug: () => {},
    connectHeaders: {
      Authorization: token ? `Bearer ${token}` : "",
    },
  });

  return client;
}