import { async, ComponentFixture, TestBed } from '@angular/core/testing';

import { InspectionparamatersFormComponent } from './inspectionparamaters-form.component';

describe('InspectionparamatersFormComponent', () => {
  let component: InspectionparamatersFormComponent;
  let fixture: ComponentFixture<InspectionparamatersFormComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [ InspectionparamatersFormComponent ]
    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(InspectionparamatersFormComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
