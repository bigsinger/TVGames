package com.bigsinger.tvtank;

import android.content.Context;
import android.util.AtomicFile;
import android.util.Log;
import java.io.*;

final class SaveStore {
    private final AtomicFile file;
    SaveStore(Context context) {
        file=new AtomicFile(new File(context.getFilesDir(),"campaign.bin"));
    }

    Profile read() {
        try (ObjectInputStream in=new ObjectInputStream(new BufferedInputStream(file.openRead()))) {
            return (Profile)in.readObject();
        } catch (FileNotFoundException firstLaunch) {
            return new Profile();
        } catch (IOException | ClassNotFoundException | RuntimeException e) {
            Log.e("TVTank","存档读取失败",e);
            return new Profile();
        }
    }

    boolean write(Profile profile) {
        profile.update();
        FileOutputStream out=null;
        try {
            out=file.startWrite();
            ObjectOutputStream objects=new ObjectOutputStream(new BufferedOutputStream(out));
            objects.writeObject(profile);
            objects.flush();
            file.finishWrite(out);
            return true;
        } catch (IOException e) {
            if (out!=null) file.failWrite(out);
            Log.e("TVTank","存档写入失败",e);
            return false;
        }
    }
}
