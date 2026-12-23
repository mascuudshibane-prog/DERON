#if UNITY_EDITOR
using UnityEditor;
using UnityEditor.SceneManagement;
using UnityEngine;
using UnityEngine.SceneManagement;
using DERON;

public static class DeronSceneBuilder
{
    [MenuItem("DERON/Build Prototype World")]
    public static void Build()
    {
        Scene scene = EditorSceneManager.NewScene(NewSceneSetup.EmptyScene, NewSceneMode.Single);
        GameObject world = new GameObject("DERON_World");

        GameObject ground = GameObject.CreatePrimitive(PrimitiveType.Plane);
        ground.name = "Terrain_Base";
        ground.transform.localScale = new Vector3(18, 1, 18);
        ground.GetComponent<Renderer>().sharedMaterial = Material(new Color(.22f, .29f, .22f));

        for (int i = 0; i < 35; i++)
        {
            GameObject rock = GameObject.CreatePrimitive(PrimitiveType.Cube);
            rock.name = "World_Rock_" + i;
            rock.transform.position = new Vector3(Random.Range(-75,75), .5f, Random.Range(-75,75));
            rock.transform.localScale = new Vector3(Random.Range(2,7), Random.Range(1,5), Random.Range(2,7));
            rock.GetComponent<Renderer>().sharedMaterial = Material(new Color(.28f,.29f,.3f));
            rock.transform.SetParent(world.transform);
        }

        GameObject player = GameObject.CreatePrimitive(PrimitiveType.Capsule);
        player.name = "DERON_Player";
        player.tag = "Player";
        player.transform.position = new Vector3(0, 2, 0);
        Object.DestroyImmediate(player.GetComponent<CapsuleCollider>());
        CharacterController cc = player.AddComponent<CharacterController>();
        cc.height = 2f; cc.radius = .42f; cc.center = new Vector3(0,1,0);
        player.AddComponent<DeronPlayerController>();
        player.AddComponent<DeronPlayerHealth>();
        GameObject pivot = new GameObject("CameraPivot");
        pivot.transform.SetParent(player.transform);
        pivot.transform.localPosition = new Vector3(0,1.55f,0);
        GameObject cam = new GameObject("Main Camera");
        cam.tag = "MainCamera";
        cam.transform.SetParent(pivot.transform);
        cam.transform.localPosition = new Vector3(0,1.2f,-5f);
        cam.transform.localRotation = Quaternion.identity;
        cam.AddComponent<Camera>();
        cam.AddComponent<AudioListener>();
        player.GetComponent<DeronPlayerController>().cameraPivot = pivot.transform;
        DeronWeapon weapon = player.AddComponent<DeronWeapon>();
        weapon.aimCamera = cam.GetComponent<Camera>();

        GameObject controls = new GameObject("DERON_MobileControls");
        controls.AddComponent<DeronMobileControls>();
        GameObject systems = new GameObject("DERON_GameSystems");
        systems.AddComponent<DeronMissionManager>();
        systems.AddComponent<DeronHUD>();

        for (int i = 0; i < 8; i++)
        {
            GameObject enemy = GameObject.CreatePrimitive(PrimitiveType.Capsule);
            enemy.name = "Enemy_Soldier_" + (i + 1);
            enemy.transform.position = new Vector3(Random.Range(-45,45), 1, Random.Range(20,65));
            Object.DestroyImmediate(enemy.GetComponent<CapsuleCollider>());
            CharacterController ec = enemy.AddComponent<CharacterController>();
            ec.height = 2; ec.radius = .45f; ec.center = new Vector3(0,1,0);
            enemy.AddComponent<DeronEnemyAI>();
            enemy.GetComponent<Renderer>().sharedMaterial = Material(new Color(.35f,.12f,.1f));
        }

        GameObject light = new GameObject("Sun");
        Light sun = light.AddComponent<Light>();
        sun.type = LightType.Directional;
        sun.intensity = 1.2f;
        light.transform.rotation = Quaternion.Euler(50,-30,0);
        RenderSettings.ambientLight = new Color(.42f,.43f,.46f);

        PlayerSettings.productName = "DERON";
        PlayerSettings.companyName = "DERON Studio";
        PlayerSettings.bundleVersion = "0.1.0";
        PlayerSettings.SetApplicationIdentifier(BuildTargetGroup.Android, "com.deronstudio.openworld");
        PlayerSettings.Android.minSdkVersion = AndroidSdkVersions.AndroidApiLevel26;
        PlayerSettings.defaultInterfaceOrientation = UIOrientation.LandscapeLeft;

        string path = "Assets/DERON/Scenes/DERON_Prototype.unity";
        System.IO.Directory.CreateDirectory("Assets/DERON/Scenes");
        EditorSceneManager.SaveScene(scene, path);
        EditorBuildSettings.scenes = new[] { new EditorBuildSettingsScene(path, true) };
        AssetDatabase.SaveAssets();
        Debug.Log("DERON prototype scene created. This is a greybox foundation, not final production art.");
    }

    static Material Material(Color color)
    {
        Shader shader = Shader.Find("Universal Render Pipeline/Lit");
        if (shader == null) shader = Shader.Find("Standard");
        Material mat = new Material(shader);
        mat.color = color;
        return mat;
    }
}
#endif