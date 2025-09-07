package com.game.basic;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.ApplicationListener;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;

import static com.badlogic.gdx.scenes.scene2d.utils.TiledDrawable.draw;

/** {@link com.badlogic.gdx.ApplicationListener} implementation shared by all platforms. */
public class Main implements ApplicationListener {
    private SpriteBatch batch;
    private Texture image;

    Texture backgroundTexture;
    Texture bucketTexture;
    Texture dropTexture;
    Sound dropSound;
    Music music;

    SpriteBatch spriteBatch;
    FitViewport viewport;

    Sprite bucketSprite;

    Vector2 touchPos;  // khai bao cai nay de lam gi?

    Array<Sprite> dropSprites;

    float dropTimer;

    Rectangle bucketRetangle;
    Rectangle dropRetangle;

    @Override
    public void create() {
        //batch = new SpriteBatch();
        //image = new Texture("libgdx.png");
        backgroundTexture = new Texture("background.png");
        bucketTexture = new Texture("bucket.png");
        dropTexture = new Texture("drop.png");
        dropSound = Gdx.audio.newSound(Gdx.files.internal("drop.mp3"));
        music = Gdx.audio.newMusic(Gdx.files.internal("music.mp3"));

        spriteBatch = new SpriteBatch();
        viewport = new FitViewport(8,5);


        bucketSprite = new Sprite(bucketTexture);
        bucketSprite.setSize(1,1);

        //Rectangle
        //bucketSrpite.setX(22);

        touchPos = new Vector2();

        dropSprites = new Array<>();

        bucketRetangle = new Rectangle();
        dropRetangle = new Rectangle();

        music.setLooping(true);
        music.setVolume(5f);
        music.play();
    }

    @Override
    public void resize(int width, int height){
        viewport.update(width, height, true);


    }

    @Override
    public void render() {
//        ScreenUtils.clear(0.15f, 0.15f, 0.2f, 1f);
//        batch.begin();
//        batch.draw(image, 140, 210);
//        batch.end();
        input();
        logic();
        draw();

    }

    private void input(){
        float speed = 4f;
        float delta = Gdx.graphics.getDeltaTime();

        if (Gdx.input.isKeyPressed(Input.Keys.RIGHT)){
            bucketSprite.translateX(speed*delta);
        } else if (Gdx.input.isKeyPressed(Input.Keys.LEFT)){
            bucketSprite.translateX(-speed*delta);}
//dat kiem tra cham trog input

        if (Gdx.input.isTouched()) { // ham nay khi cham/ click thi cai bucketSprite chay toi vitri cham
//            int x = Gdx.input.getX();
//            int y = Gdx.input.getY();
//            System.out.println("Touched at: " + x + ", " + y);
            touchPos.set(Gdx.input.getX(),Gdx.input.getY());
            viewport.unproject(touchPos);
            bucketSprite.setCenterX(touchPos.x);
        }

    }



    private void logic(){

        float worldWidth = viewport.getWorldWidth();
        float worldHeight = viewport.getWorldHeight();

        float bucketWidth = bucketSprite.getWidth();
        float buckerHeight = bucketSprite.getHeight();

        // chan cho cai xo di chuyen trong khoang cach 2 ben
        bucketSprite.setX(MathUtils.clamp(bucketSprite.getX(), 0 , worldWidth - bucketWidth));

        float delta = Gdx.graphics.getDeltaTime();


        bucketRetangle.set(bucketSprite.getX(), bucketSprite.getY(), bucketWidth, buckerHeight);


//        for (Sprite dropSprite : dropSprites){
//            dropSprite.translateY(-2f * delta);
//        }
        //xoa vong for nay de doi thanh vong for logic khac

        for(int i = dropSprites.size - 1; i >= 0; i--){
            Sprite dropSprite = dropSprites.get(i);
            float dropWidth = dropSprite.getWidth();
            float dropHeight = dropSprite.getHeight();

            dropSprite.translateY((-2f * delta));
            dropRetangle.set(dropSprite.getX(), dropSprite.getY(), dropWidth, dropHeight);

            if(dropSprite.getY() < -dropHeight ) dropSprites.removeIndex(i); // xoa giot nuoc ?
            else if(bucketRetangle.overlaps(dropRetangle)){
                dropSprites.removeIndex(i);
                dropSound.play();
            }
        }

        /*
        createDroplet();// cai nay de lam j
        // khi thêm dòng trên vào thì nước rơi nhiều đầy màn hình, cần xử lý để rơi từng giọt thi

         */

        dropTimer += delta;
        if(dropTimer > 1f){
            dropTimer = 0;
            createDroplet();
        }

        // dong ben tren giup nuoc roi tung giot

    }

    private void draw(){
        ScreenUtils.clear(Color.BLACK);
        viewport.apply();
        spriteBatch.setProjectionMatrix(viewport.getCamera().combined);
        spriteBatch.begin();

        float worldWidth = viewport.getWorldWidth();
        float worldHeight = viewport.getWorldHeight();
        //them hinh nen, nhung bi mat cai xô nếu vẽ sau cái xô, vậy lên phải vẽ cái nên trước rồi vẽ cái xô
        spriteBatch.draw(backgroundTexture,0,0,worldWidth,worldHeight);
        // đặt cái xô ở góc dưới bên trái ( vẽ tọa độ dạng lưới)
       // spriteBatch.draw(bucketTexture,0,0,1,1);
        //cái dòng bên trên vẽ xô tĩnh, xóa đi xài dòng ve ben duoi de cai xo di chyen duoc


        for(Sprite dropSprite : dropSprites){
            dropSprite.draw(spriteBatch);
        }
        bucketSprite.draw(spriteBatch); // de lam gi nhi
        spriteBatch.end();

    }

    private void createDroplet() {
        float dropWight = 1;
        float dropHeight = 1;
        float worldWight = viewport.getWorldWidth();
        float worldHeight = viewport.getWorldHeight();

        Sprite dropSprite = new Sprite(dropTexture);
        dropSprite.setSize(dropWight,dropHeight);

        dropSprite.setX(MathUtils.random(0f, worldWight-dropWight));
        dropSprite.setY(worldHeight);
        dropSprites.add(dropSprite);
    }


    @Override
    public void pause() {
        // xử lý khi game bị tạm dừng (ví dụ minimize cửa sổ)
    }

    @Override
    public void resume() {
        // xử lý khi game tiếp tục (ví dụ mở lại cửa sổ)
    }

    @Override
    public void dispose() {
        spriteBatch.dispose();
        backgroundTexture.dispose();
        bucketTexture.dispose();
        dropTexture.dispose();
        dropSound.dispose();
        music.dispose();
    }
}
