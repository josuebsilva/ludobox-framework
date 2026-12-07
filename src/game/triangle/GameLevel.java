/**
 * @author       Josué Barbosa <contato.josuebarbosa@gmail.com>
 * @copyright    2026 Ludobox Studio.
 * @license      {@link https://opensource.org/licenses/MIT|MIT License}
 */

package game.triangle;

import java.util.Random;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.g3d.utils.shapebuilders.BoxShapeBuilder;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.Body;
import com.badlogic.gdx.physics.box2d.BodyDef;
import com.badlogic.gdx.physics.box2d.Box2D;
import com.badlogic.gdx.physics.box2d.Box2DDebugRenderer;
import com.badlogic.gdx.physics.box2d.CircleShape;
import com.badlogic.gdx.physics.box2d.Fixture;
import com.badlogic.gdx.physics.box2d.FixtureDef;
import com.badlogic.gdx.physics.box2d.PolygonShape;
import com.badlogic.gdx.physics.box2d.World;
import com.badlogic.gdx.physics.box2d.BodyDef.BodyType;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Label.LabelStyle;

import core.com.ludobox.components.RigidBody2D;
import core.com.ludobox.components.SpriteRenderer;
import core.com.ludobox.core.Config;
import core.com.ludobox.core.Ludobox;
import core.com.ludobox.core.physics.Physics;
import core.com.ludobox.gameobjects.GameObject;
import core.com.ludobox.scenes.Scene;

import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.JsonReader;
import com.badlogic.gdx.utils.JsonValue;

public class GameLevel extends Scene{
    private Label label;
    private int score = 0;
    GameObject player;
    GameObject bg;

    @Override
    public void onCreate() {

        System.out.println("My game");
        assetLoader.loadTexture("assets/pack.png");

        BitmapFont font = new BitmapFont();
        LabelStyle labelStyle = new LabelStyle();
        labelStyle.fontColor = Color.WHITE;
        labelStyle.font = font;
        label = new Label("Score: 0", labelStyle);
        label.setPosition(0, Config.HEIGHT - 100);
        application.getStage().addActor(label);

        SpriteRenderer bgSprite = new SpriteRenderer(assetLoader.loadTexture("assets/bg_rect.png"), Config.WIDTH, Config.HEIGHT);
        bgSprite.setPivot(Config.WIDTH / 2, Config.HEIGHT / 2);
        bg = instantiate("background",0, 0);
        bg.transform.zIndex = 0;
        bg.addComponent(bgSprite);

        TextureAtlas atlas = assetLoader.loadAtlas("assets/pack.atlas");
        

        TextureAtlas.AtlasRegion regionPlayer = atlas.findRegion("triagle");
        SpriteRenderer renderPlayer = new SpriteRenderer(regionPlayer, 100, 100);
        player = instantiate("character",199, 200);
        player.addComponent(renderPlayer);
        renderPlayer.setPivot(100 / 2, 100 / 2);

        JsonValue map = new JsonReader().parse(Gdx.files.internal("assets/teste/Untitled-export/scenes/Untitled.scene.json"));
        JsonValue entities = map.get("entities");

        for (JsonValue entity : entities) {
            
            JsonValue transform = entity.get("transform");
            JsonValue position = transform.get("position");
            JsonValue scale = transform.get("scale");
            //int rotation = transform.getInt("position");

            GameObject gameObject = instantiate(entity.getString("id"), position.getFloat("x"), position.getFloat("y") );
            JsonValue components = entity.get("components");
            for (JsonValue component : components) {
                String type = component.getString("type");
                JsonValue fields = component.get("fields");
                switch (type) {
                    case "SpriteRenderer":
                        String texturePath = "assets/teste/Untitled-export/assets/"+fields.getString("texture");
                        JsonValue size = fields.get("size");
                        JsonValue pivot = fields.get("pivot");
                        SpriteRenderer spriteRenderer = new SpriteRenderer(assetLoader.loadTexture(texturePath), size.getFloat("x"), size.getFloat("y"));
                        gameObject.transform.setScale( scale.getFloat("x"), scale.getFloat("y"));
                        spriteRenderer.setPivot(pivot.getFloat("x"), pivot.getFloat("y"));
                        
                        gameObject.addComponent(spriteRenderer);
                        break;
                    case "RigidBody2D":
                        //Physics
                        RigidBody2D.Type typeBody = RigidBody2D.Type.valueOf(fields.getString("type"));
                        RigidBody2D rigidBody2D = new RigidBody2D(typeBody);
                        rigidBody2D.useGravity = fields.getBoolean("useGravity");
                        rigidBody2D.gravityScale = fields.getFloat("gravityScale");
                        rigidBody2D.mass = fields.getFloat("mass");
                        gameObject.addComponent(rigidBody2D);
                        break;
                    default:
                        break;
                }
            }

            /*if(object.has("physics")) {
                RigidBody2D goundRigid = new RigidBody2D(RigidBody2D.Type.Static);
                gameObject.addComponent(goundRigid);
            }*/
        }
    }

    @Override
    public void onUpdate(float deltaTime) {
        if(Gdx.input.isButtonJustPressed(Input.Buttons.LEFT)) {
            player.getComponent(RigidBody2D.class).addImpulse(0, 320);
        }
        //player.getComponent(RigidBody2D.class).setVelocityX(270);
    }

    @Override
    public void onLateUpdate(float deltaTime) {
        /*camera.position.x += (player.transform.getX() - camera.position.x) * 5 * deltaTime;
        camera.position.y += (player.transform.getY() - camera.position.y) * 5 * deltaTime; */

        bg.transform.setPosition(camera.position.x, camera.position.y);
    }

    Array<Body> bodies = new Array<Body>();

    @Override
    public void onRender(float deltaTime) {
    }
}
