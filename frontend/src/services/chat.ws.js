import { Client } from "@stomp/stompjs";
import SockJS from "sockjs-client";
import tokenService from "./token.service";

export function createStompClient() {
  const jwt = tokenService.getLocalAccessToken();

  const socketFactory = () => new SockJS("http://localhost:8080/ws");

  const client = new Client({
    webSocketFactory: socketFactory,
    reconnectDelay: 3000,
    connectHeaders: jwt ? { Authorization: `Bearer ${jwt}` } : {},
    debug: () => {},
  });

  return client;
}