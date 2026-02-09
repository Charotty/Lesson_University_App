#!/usr/bin/env python3
"""
Layout validation script for Android XML layouts
"""

import re
import xml.etree.ElementTree as ET
from pathlib import Path

def validate_layout(layout_file):
    """Validate Android layout file for common issues"""
    issues = []
    
    try:
        tree = ET.parse(layout_file)
        root = tree.getroot()
        
        # Check for proper padding
        padding_top = root.get('android:paddingTop')
        padding_bottom = root.get('android:paddingBottom')
        
        if padding_top and int(padding_top.replace('dp', '')) < 60:
            issues.append("Low top padding - may overlap with status bar")
            
        if padding_bottom and int(padding_bottom.replace('dp', '')) < 60:
            issues.append("Low bottom padding - may overlap with navigation")
        
        # Check for constraint conflicts
        constraints = {}
        for elem in root.iter():
            elem_id = elem.get('android:id')
            if elem_id and elem_id.startswith('@+id/'):
                elem_id = elem_id.replace('@+id/', '')
                
                # Check constraint references
                for attr in elem.attrib:
                    if attr.startswith('app:layout_constraint') and 'toBottomOf' in attr:
                        ref = elem.attrib[attr]
                        if ref.startswith('@id/'):
                            ref_id = ref.replace('@id/', '')
                            if ref_id not in constraints:
                                constraints[ref_id] = []
                            constraints[ref_id].append(elem_id)
        
        # Check for missing IDs
        all_ids = set()
        for elem in root.iter():
            elem_id = elem.get('android:id')
            if elem_id and elem_id.startswith('@+id/'):
                all_ids.add(elem_id.replace('@+id/', ''))
            elif elem_id and elem_id.startswith('@id/'):
                all_ids.add(elem_id.replace('@id/', ''))
        
        for ref_id in constraints:
            if ref_id not in all_ids:
                issues.append(f"Missing reference: {ref_id} is referenced but not defined")
        
        return issues
        
    except ET.ParseError as e:
        return [f"XML parsing error: {e}"]

def main():
    layout_file = Path("app/src/main/res/layout/fragment_profile_final.xml")
    
    if not layout_file.exists():
        print(f"Layout file not found: {layout_file}")
        return
    
    print(f"Validating layout: {layout_file}")
    issues = validate_layout(layout_file)
    
    if issues:
        print("\nIssues found:")
        for issue in issues:
            print(f"  - {issue}")
    else:
        print("\nNo layout issues found!")
    
    print("\nLayout structure analysis:")
    tree = ET.parse(layout_file)
    root = tree.getroot()
    
    def analyze_element(elem, level=0):
        indent = "  " * level
        elem_id = elem.get('android:id', 'no-id')
        elem_class = elem.tag.split('.')[-1] if '.' in elem.tag else elem.tag
        print(f"{indent}- {elem_class} ({elem_id})")
        
        for child in elem:
            analyze_element(child, level + 1)
    
    analyze_element(root)

if __name__ == "__main__":
    main()
