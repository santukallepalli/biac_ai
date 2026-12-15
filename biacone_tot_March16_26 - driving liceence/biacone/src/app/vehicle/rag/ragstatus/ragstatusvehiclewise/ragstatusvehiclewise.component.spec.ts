import { async, ComponentFixture, TestBed } from '@angular/core/testing';

import { RagstatusvehiclewiseComponent } from './ragstatusvehiclewise.component';

describe('RagstatusvehiclewiseComponent', () => {
  let component: RagstatusvehiclewiseComponent;
  let fixture: ComponentFixture<RagstatusvehiclewiseComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [ RagstatusvehiclewiseComponent ]
    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(RagstatusvehiclewiseComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
