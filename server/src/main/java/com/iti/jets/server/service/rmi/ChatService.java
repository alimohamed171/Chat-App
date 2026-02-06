package com.iti.jets.server.service.rmi;


import com.iti.jets.common.dto.model.MessageDTO;
import com.iti.jets.common.dto.model.NotificationDTO;
import com.iti.jets.common.dto.model.UserDTO;
import com.iti.jets.common.dto.response.BaseResponse;
import com.iti.jets.common.dto.response.BaseResponseWithListData;
import com.iti.jets.common.enums.ChatType;
import com.iti.jets.common.enums.MessageType;
import com.iti.jets.common.enums.NotificationType;
import com.iti.jets.common.rmi.server.IChatService;
import com.iti.jets.server.service.business.ChatBusinessService;
import com.iti.jets.server.service.business.NotificationBusinessService;
import com.iti.jets.server.util.ClientManager;
import com.iti.jets.server.util.ResponseFactory;

import java.io.*;
import javax.rmi.ssl.SslRMIClientSocketFactory;
import javax.rmi.ssl.SslRMIServerSocketFactory;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.time.LocalDateTime;

public class ChatService extends UnicastRemoteObject implements IChatService {

    private final ChatBusinessService chatBusinessService;
    private final NotificationBusinessService notificationBusinessService;
    private final ClientManager clientManager;
    private static final String UPLOAD_PATH = "server_storage/uploads/";

    public ChatService(ChatBusinessService chatBusinessService, NotificationBusinessService notificationBusinessService) throws RemoteException {
//        super(0,new SslRMIClientSocketFactory(),
//                new SslRMIServerSocketFactory());
        this.chatBusinessService = chatBusinessService;
        this.notificationBusinessService = notificationBusinessService;
        this.clientManager = ClientManager.getInstance();
    }

    @Override
    public BaseResponseWithListData<MessageDTO> openDirectChat(int userA, int userB) throws RemoteException {
        return chatBusinessService.handleOpenDirectChat(userA, userB);
    }

    @Override
    public BaseResponse<ChatType> getChatType(int chatId) throws RemoteException {
        return chatBusinessService.getChatTypeLogic(chatId);
    }

    @Override
    public BaseResponse<Void> sendMessage(MessageDTO message, boolean isGroup) throws RemoteException {
        BaseResponseWithListData<Integer> res = chatBusinessService.handleSendMessage(message);

        if (res.isSuccess()) {
            for (Integer receiverId : res.getData()) {
                // Notify all receivers using callback
                clientManager.notifyMessageReceived(receiverId, message);

                // Create notification
                NotificationDTO notification = new NotificationDTO();
                notification.setReceiverId(receiverId);
                notification.setSenderId(message.getSender().getUserId());
                notification.setNotificationType(NotificationType.MESSAGE);
                if (isGroup) {
                    notification.setContent(
                            "New message from " + message.getSender().getUserName() + " in a group"
                    );
                } else {
                    notification.setContent(
                            "New message from " + message.getSender().getUserName()
                    );
                }
                notification.setTime(LocalDateTime.now());

                // Save notification in DB
                notificationBusinessService.sendNotificationLogic(notification);
            }
            return ResponseFactory.successResponse(null, res.getMessage());
        } else {
            return ResponseFactory.failureResponse(res.getMessage());
        }
    }

    @Override
    public BaseResponse<Void> sendFileChunk(int chatId, UserDTO sender, String fileName, byte[] chunk, boolean isLast, boolean isGroup) throws RemoteException {
        File directory = new File(UPLOAD_PATH);
        if (!directory.exists())
            directory.mkdirs();

        File serverFile = new File(UPLOAD_PATH + sender.getUserId() + "_" + fileName);

        try (FileOutputStream fos = new FileOutputStream(serverFile, true)) {
            fos.write(chunk);
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        }
        if (isLast) {
            MessageDTO fileMsg = new MessageDTO();
            fileMsg.setChatId(chatId);
            fileMsg.setSenderId(sender.getUserId());
            fileMsg.setMessageType(MessageType.FILE);
            fileMsg.setContent(fileName);
            fileMsg.setFilePath(serverFile.getAbsolutePath());
            fileMsg.setSentAt(LocalDateTime.now());
            fileMsg.setSender(sender);
            sendMessage(fileMsg, isGroup);
        }
        return ResponseFactory.successResponse(null, "Chunk received");
    }

    @Override
    public byte[] downloadFileChunk(String filePath, long offset, int length) throws RemoteException {
        File file = new File(filePath);
        if (!file.exists()) return null;

        try (RandomAccessFile raf = new RandomAccessFile(file, "r")) {
            long remaining = file.length() - offset;
            int bytesToRead = (int) Math.min(length, remaining);

            byte[] data = new byte[bytesToRead];
            raf.seek(offset);
            raf.readFully(data);

            return data;
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }


}
