import { useState, useRef, useEffect} from 'react';
import Editor from '@monaco-editor/react';
import { Button } from '@/components/ui/button';
import { ShareButton } from '@/components/custom/share-button';
import { Dialog, DialogClose, DialogContent, DialogFooter, DialogHeader, DialogTitle, DialogTrigger } from '@/components/ui/dialog';
import { Select, SelectContent, SelectGroup, SelectItem, SelectTrigger, SelectValue } from '@/components/ui/select';
import { ChevronLeft } from 'lucide-react';
import { useNavigate, useParams, useLocation } from 'react-router-dom';
import { Label } from '@radix-ui/react-label';
import { Input } from '@/components/ui/input';
import { useTheme } from '@/components/theme-provider';
import { useToast } from "@/components/ui/use-toast";

interface SelectedFile {
  fileName: string;
  code: string;
}

function CodeEditor() {
  const API_GATEWAY_URL = "http://localhost:8082";
  const { projectName } = useParams();
  const { state } = useLocation();
  const sourceFiles = state?.jsonSourceFiles || [];
  
  const editorRef = useRef(null);
  const [isSaved, setIsSaved] = useState(false);

  const navigate = useNavigate();
  // const [files, setFiles] = useState([
  //   { name: 'sample1', type: 'java', content: 'System.out.println("Sample 1!");' },
  //   { name: 'sample2', type: 'java', content: 'System.out.println("Sample 2!");' },
  //   { name: 'sample3', type: 'cpp', content: 'std::cout << "No need to store this string";' },
  // ]);
  const [files, setFiles] = useState<{ fileName: string; code: string }[]>(JSON.parse(sourceFiles || "[]"));
  // const [files, setFiles] = useState(sourceFiles);
  const [newFileName, setNewFileName] = useState("");
  const [newFileType, setNewFileType] = useState("");
  const [selectedFile, setSelectedFile] = useState<SelectedFile>({
    fileName: "",
    code: "",
  });
  const [compiledOutput, setCompiledOutput] = useState<string>("");
  const { theme, setTheme } = useTheme();

  useEffect(() => {
    const fetchDarkMode = async () => {
      try {
        const response = await fetch(`${API_GATEWAY_URL}/api/dark-mode`);
        if (response.ok) {
          const isDarkMode = await response.json();
          setTheme(isDarkMode ? "dark" : "light");
        } else {
          console.error("Failed to fetch dark mode status");
        }
      } catch (error) {
        console.error("Error fetching dark mode status:", error);
      }
    };

    const intervalId = setInterval(fetchDarkMode, 5000);
    fetchDarkMode();

    return () => clearInterval(intervalId);
  }, []);

  const { toast } = useToast();

  const handleSave = () => {
    const requestOptions = {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(selectedFile),
    };
    fetch(
      `${API_GATEWAY_URL}/api/projects/sources?projectName=${projectName}`,
      requestOptions
    );
    setIsSaved(true);
  };

  const handleCompile = async () => {
    // Logic for compiling
    try {
      if (isSaved) {
        const requestOptions = {
          method: "POST",
          headers: { "Content-Type": "application/json" },
          body: JSON.stringify(selectedFile),
        };
        await fetch(`${API_GATEWAY_URL}/api/compile`, requestOptions)
          .then((response) => {
            if (!response.ok) {
              throw new Error("Failed to compile the code.");
            } else {
              return response.json();
            }
          })
          .then((data) => {
            if (data.compilable) {
              setCompiledOutput("The file is compilable\n" + data.stdout);
            } else {
              setCompiledOutput("The file is not compilable\n" + data.stderr);
            }
          });
      }
    } catch (error) {
      console.error("An error occurred:", error);
      setCompiledOutput("An error occurred while compiling the code: " + error);
    }
  };

  const handleBack = () => {
    navigate(-1);
  };

  const handleCreateFile = async () => {
    if (!newFileName.trim() || !newFileType.trim()) {
      return;
    }

    if (files.some((file) => file.fileName == newFileName + "." + newFileType)) {
      toast({
        title: "File already exists",
        description: "Create a file with a different name.",
      });
      return;
    }

    const newFile = {
      // newFileName is not allowed to contain any '.' character
      fileName: newFileName.replace(/\..*$/, "") + "." + newFileType,
      code: "// Start writing your code here",
    };

    const requestOptions = {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(newFile),
    };
    try {
      console.log("New file: ", newFile);
      const response = await fetch(
        `${API_GATEWAY_URL}/api/projects/sources?projectName=${projectName}`,
        requestOptions
      );
      if (!response.ok) {
        throw new Error("Failed to create file");
      }
      const resFile = await response.json();
      setFiles((prev) => [...prev, resFile]);
      setNewFileName("");
      setNewFileType("");
    } catch (error) {
      console.error("Error creating file:", error);
    }
  };

  const handleDeleteFile = async () => {
    const requestOptions = {
      method: "DELETE",
      headers: { "Content-Type": "application/json" },
      // body: JSON.stringify(selectedFile),
    };
    try {
      const response = await fetch(
        `${API_GATEWAY_URL}/api/projects/sources?projectName=${projectName}&fileName=${selectedFile.fileName}`,
        requestOptions
      );
      if (!response.ok) {
        throw new Error("Failed to delete file.");
      }

      const updatedFiles = files.filter(
        (file) => file.fileName !== selectedFile.fileName
      );
      setFiles(updatedFiles);
      setSelectedFile({ fileName: "", code: "" });
    } catch (error) {
      console.error("Error deleting file:", error);
    }
  };

  // selects file to view
  const handleClick = async (fileName: string) => {
    try {
      const requestOptions = {
        method: "GET",
        headers: { "Content-Type": "application/json" },
      };
      const response = await fetch(
        `http://localhost:8082/api/projects/sources?projectName=${projectName}&fileName=${fileName}`,
        requestOptions
      );
      const data = await response.json();
      const { project, ...selectedFile } = data;
      setSelectedFile(selectedFile); 
    } catch (error) {
      console.error("Error fetching file:", error);
    }
  };


  const handleEditorDidMount = (editor: any) => {
    editorRef.current = editor;
  };

  const handleEditorChange = (value: any) => {
    setSelectedFile((prev) => ({ ...prev, code: value }));
    setIsSaved(false);
  };

  const getFileType = (fileName: string) => {
    const fileExtension = fileName.split(".").pop();
    if (fileExtension === "c") {
      return "c";
    }
    return "java";
  };

  // useEffect(() => {
  //   getFiles();
  // }, []);

  return (
    <div className="flex">
      <div className="flex flex-col p-4 h-screen w-1/6 border-r border-slate-400">
        <div className="flex items-center mb-4">
          <Button variant="outline" size="icon" onClick={handleBack}>
            <ChevronLeft className="h-4 w-4" />
          </Button>
          <div className="text-xl font-bold ml-2">TUM</div>
        </div>
        <div className="text-xl font-bold mb-4">{projectName}</div>
        <Dialog>
          <DialogTrigger asChild>
            <Button>Create New File</Button>
          </DialogTrigger>
          <DialogContent className="p-4">
            <DialogHeader>
              <DialogTitle>Create a new file</DialogTitle>
            </DialogHeader>
            <div className="space-y-4">
              <div>
                <Label htmlFor="fileName" className="block">
                  File Name
                </Label>
                <Input
                  id="fileName"
                  placeholder="File Name"
                  value={newFileName}
                  onChange={(e) => setNewFileName(e.target.value)}
                  className="w-full"
                />
              </div>
              <div>
                <Label htmlFor="fileType" className="block">
                  File Type
                </Label>
                <Select
                  value={newFileType}
                  onValueChange={(value) => setNewFileType(value)}
                >
                  <SelectTrigger>
                    <SelectValue placeholder="Select a file type" />
                  </SelectTrigger>
                  <SelectContent>
                    <SelectGroup>
                      <SelectItem value="c">C</SelectItem>
                      <SelectItem value="java">Java</SelectItem>
                    </SelectGroup>
                  </SelectContent>
                </Select>
              </div>
            </div>
            <DialogFooter className="mt-4 flex justify-end">
              <DialogClose asChild>
                <Button variant="outline">Cancel</Button>
              </DialogClose>
              <DialogClose asChild>
                <Button onClick={handleCreateFile}>Create</Button>
              </DialogClose>
            </DialogFooter>
          </DialogContent>
        </Dialog>
        <ul className="mt-4 space-y-2">
          {files.map((file, index) => (
            <li key={index}>
              <div className="break-all">
                <button
                  className={`cursor-pointer ${
                    selectedFile.fileName === file.fileName
                      ? "text-blue-500 font-bold"
                      : ""
                  }`}
                  onClick={() => handleClick(file.fileName)}
                >
                  {file.fileName}
                  {/* .{file.type} */}
                </button>
              </div>
            </li>
          ))}
        </ul>
      </div>
      <div className="flex flex-col w-full">
        <div className="flex items-center justify-between p-4 w-full border-b border-slate-400">
          <div>
            <ShareButton projectName={projectName} />
          </div>

          {selectedFile ? ( // Only render the buttons if a file is selected
            <>
              <div>
                <Button onClick={handleSave}>Save</Button>
                <Button
                  onClick={handleCompile}
                  className="ml-2"
                  disabled={!isSaved}
                >
                  Compile
                </Button>
                <Button onClick={() => handleDeleteFile()}>Delete</Button>
              </div>
            </>
          ) : (
            <p>Please choose a file</p>
          )}
        </div>
        <div>
          <Editor
            theme={theme === "dark" ? "vs-dark" : "light"}
            height="70vh"
            defaultLanguage="java"
            language={getFileType(selectedFile?.fileName)}
            defaultValue="// let's write some broken code 😈"
            value={selectedFile?.code}
            onMount={handleEditorDidMount}
            onChange={handleEditorChange}
          />
        </div>
        <div className="h-full bg-black p-3">
          <h1 className="text-white text-xl py-2">Output</h1>
          <p className="text-white">{compiledOutput}</p>
        </div>
      </div>
    </div>
  );
}

export default CodeEditor;
